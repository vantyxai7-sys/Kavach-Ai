package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.security.OperationType
import com.example.core.security.handleFirestoreError
import com.example.domain.model.FamilyAlert
import com.example.domain.model.FamilyCircle
import com.example.domain.model.FamilyInvitation
import com.example.domain.model.FamilyMember
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class FamilyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUser(): Pair<String, String> {
        val user = auth.currentUser
            ?: throw IllegalStateException("Please sign in with Google to use Family Circle.")
        val uid = user.uid
        val name = (user.displayName?.trim().takeIf { !it.isNullOrBlank() } ?: "Family Member").take(80)
        return uid to name
    }

    /**
     * Observes all families where the current user is a member (aligned with allow list rule).
     */
    fun observeMyFamilies(userId: String): Flow<List<FamilyCircle>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "families"
        emitAll(
            db.collection("families")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyCircle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    /**
     * Creates a new Family Circle and the creator's ADMIN member doc atomically.
     */
    suspend fun createFamily(familyName: String): Result<String> {
        val cleanName = familyName.trim().take(60)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Family name must be at least 2 characters."))
        }
        val (uid, displayName) = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val famRef = db.collection("families").document()
        return try {
            val batch = db.batch()
            batch.set(
                famRef,
                mapOf(
                    "name" to cleanName,
                    "createdBy" to uid,
                    "memberUids" to listOf(uid),
                    "adminUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                famRef.collection("members").document(uid),
                mapOf(
                    "uid" to uid,
                    "displayName" to displayName,
                    "role" to "ADMIN",
                    "membershipStatus" to "ACTIVE",
                    "shareAlertsEnabled" to false, // Privacy-by-default: explicit opt-in required
                    "shareEmergencyStatus" to false,
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(famRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, famRef.path)
            Result.failure(e)
        }
    }

    /**
     * Fetches each member document using individual get() calls keyed by family.memberUids
     * so rules require zero get() calls inside allow list.
     */
    suspend fun fetchFamilyMembers(family: FamilyCircle): Result<List<FamilyMember>> {
        val path = "families/${family.familyId}/members"
        return try {
            val members = family.memberUids.mapNotNull { memberUid ->
                val snap = db.collection("families").document(family.familyId)
                    .collection("members").document(memberUid).get().await()
                if (snap.exists()) {
                    snap.toObject(FamilyMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            Result.success(members)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    /**
     * Updates ONLY the current user's own sharing consent settings.
     */
    suspend fun updateMySharingPermissions(
        familyId: String,
        shareAlertsEnabled: Boolean,
        shareEmergencyStatus: Boolean
    ): Result<Unit> {
        val (uid, _) = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val path = "families/$familyId/members/$uid"
        return try {
            db.collection("families").document(familyId)
                .collection("members").document(uid)
                .update(
                    mapOf(
                        "shareAlertsEnabled" to shareAlertsEnabled,
                        "shareEmergencyStatus" to shareEmergencyStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Creates a consent-based invitation addressed to a verified email and returns a shareable invite code.
     */
    suspend fun createInvitation(
        family: FamilyCircle,
        inviteeEmail: String
    ): Result<Pair<FamilyInvitation, String>> {
        val cleanEmail = inviteeEmail.trim().lowercase()
        if (!cleanEmail.contains("@") || cleanEmail.length < 5 || cleanEmail.length > 160) {
            return Result.failure(IllegalArgumentException("Please enter a valid family member email address."))
        }
        val (uid, displayName) = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val inviteRef = db.collection("families").document(family.familyId)
            .collection("invitations").document()
        val expiresAt = Timestamp(Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000))
        return try {
            val payload = mapOf(
                "familyId" to family.familyId,
                "familyName" to family.name,
                "invitedByUid" to uid,
                "invitedByName" to displayName,
                "inviteeEmail" to cleanEmail,
                "status" to "PENDING",
                "expiresAt" to expiresAt,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            inviteRef.set(payload).await()
            val invite = FamilyInvitation(
                invitationId = inviteRef.id,
                familyId = family.familyId,
                familyName = family.name,
                invitedByUid = uid,
                invitedByName = displayName,
                inviteeEmail = cleanEmail,
                status = "PENDING",
                expiresAt = expiresAt
            )
            val inviteCode = "${family.familyId}.${inviteRef.id}"
            Result.success(invite to inviteCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, inviteRef.path)
            Result.failure(e)
        }
    }

    /**
     * Looks up a specific invitation using the shared Invite Code (<familyId>.<invitationId>).
     * Security rules permit reading ONLY if the signed-in user has a verified email matching inviteeEmail.
     */
    suspend fun lookupInvitationByCode(inviteCode: String): Result<FamilyInvitation> {
        val cleaned = inviteCode.trim()
        val parts = if (cleaned.contains(".")) cleaned.split(".") else cleaned.split(":")
        if (parts.size != 2 || parts[0].isBlank() || parts[1].isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid invite code format. Ask your family admin to share the full invite code."))
        }
        val (familyId, invitationId) = parts[0].trim() to parts[1].trim()
        val path = "families/$familyId/invitations/$invitationId"
        return try {
            val snap = db.collection("families").document(familyId)
                .collection("invitations").document(invitationId).get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("Invitation not found or already removed."))
            }
            val invite = snap.toObject(FamilyInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Unable to read invitation details."))
            Result.success(invite)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(
                IllegalStateException(
                    "Could not open invitation. Confirm you are signed in with the exact Google email that was invited."
                )
            )
        }
    }

    /**
     * Atomically accepts a PENDING invitation: transitions status -> ACCEPTED, creates MEMBER doc
     * with alert sharing OFF by default, and appends UID to family.memberUids.
     */
    suspend fun acceptInvitation(invitation: FamilyInvitation): Result<Unit> {
        val (uid, displayName) = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val famRef = db.collection("families").document(invitation.familyId)
        val inviteRef = famRef.collection("invitations").document(invitation.invitationId)
        val memberRef = famRef.collection("members").document(uid)
        return try {
            val batch = db.batch()
            batch.update(
                inviteRef,
                mapOf(
                    "status" to "ACCEPTED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                memberRef,
                mapOf(
                    "uid" to uid,
                    "displayName" to displayName,
                    "role" to "MEMBER",
                    "membershipStatus" to "ACTIVE",
                    "shareAlertsEnabled" to false,
                    "shareEmergencyStatus" to false,
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                famRef,
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "lastAcceptedInvitationId" to invitation.invitationId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, famRef.path)
            Result.failure(e)
        }
    }

    suspend fun declineInvitation(invitation: FamilyInvitation): Result<Unit> {
        val path = "families/${invitation.familyId}/invitations/${invitation.invitationId}"
        return try {
            db.collection("families").document(invitation.familyId)
                .collection("invitations").document(invitation.invitationId)
                .update(
                    mapOf(
                        "status" to "DECLINED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun listSentInvitations(familyId: String, uid: String): Result<List<FamilyInvitation>> {
        val path = "families/$familyId/invitations"
        return try {
            val snap = db.collection("families").document(familyId)
                .collection("invitations")
                .whereEqualTo("invitedByUid", uid)
                .get().await()
            val list = snap.toObjects(FamilyInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun removeMember(family: FamilyCircle, targetUid: String): Result<Unit> {
        val (uid, _) = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        if (targetUid == uid) {
            return Result.failure(IllegalArgumentException("Use 'Leave Family' instead of removing yourself."))
        }
        val famRef = db.collection("families").document(family.familyId)
        val memberRef = famRef.collection("members").document(targetUid)
        return try {
            val updatedMembers = family.memberUids.filterNot { it == targetUid }
            val batch = db.batch()
            batch.update(
                famRef,
                mapOf(
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                memberRef,
                mapOf(
                    "membershipStatus" to "REMOVED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, famRef.path)
            Result.failure(e)
        }
    }

    fun observeFamilyAlerts(familyId: String, userId: String): Flow<List<FamilyAlert>> = flow {
        if (familyId.isBlank() || userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "families/$familyId/alerts"
        emitAll(
            db.collection("families").document(familyId)
                .collection("alerts")
                .whereArrayContains("visibleToUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FamilyAlert::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    /**
     * Shares a user-approved safety alert summary (never raw message text or screenshots).
     * Requires the member's shareAlertsEnabled consent to be ON (enforced in Firestore Rules too!).
     */
    suspend fun postConsentApprovedAlert(
        family: FamilyCircle,
        category: String,
        summary: String
    ): Result<Unit> {
        val (uid, displayName) = try { requireUser() } catch (e: Exception) { return Result.failure(e) }
        val cleanSummary = summary.trim().take(280)
        if (cleanSummary.length < 5) {
            return Result.failure(IllegalArgumentException("Please write a brief summary (at least 5 characters)."))
        }
        val alertRef = db.collection("families").document(family.familyId)
            .collection("alerts").document()
        return try {
            val payload = mapOf(
                "familyId" to family.familyId,
                "authorUid" to uid,
                "authorName" to displayName,
                "category" to category,
                "summary" to cleanSummary,
                "visibleToUids" to family.memberUids.take(12),
                "createdAt" to FieldValue.serverTimestamp()
            )
            alertRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, alertRef.path)
            Result.failure(e)
        }
    }

    suspend fun cleanupUserFamiliesOnAccountDelete(uid: String) {
        try {
            val families = db.collection("families")
                .whereArrayContains("memberUids", uid)
                .get().await()
                .toObjects(FamilyCircle::class.java)

            for (family in families) {
                val famRef = db.collection("families").document(family.familyId)
                if (family.createdBy == uid && family.memberUids.size <= 1) {
                    runCatching { famRef.collection("members").document(uid).delete().await() }
                    runCatching { famRef.delete().await() }
                } else if (uid !in family.adminUids) {
                    val remaining = family.memberUids.filterNot { it == uid }
                    runCatching {
                        famRef.update(
                            mapOf(
                                "memberUids" to remaining,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    runCatching { famRef.collection("members").document(uid).delete().await() }
                }
            }
        } catch (_: Exception) {
            // Non-fatal during account cleanup; documented for server-side Cloud Function if multi-admin transfer needed.
        }
    }

    private fun handleFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
