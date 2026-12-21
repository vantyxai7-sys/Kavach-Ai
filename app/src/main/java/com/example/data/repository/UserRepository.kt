package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.security.OperationType
import com.example.core.security.handleFirestoreError
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.LearningProgressRecord
import com.example.domain.model.ScanCheckRecord
import com.example.domain.model.ScanSourceType
import com.example.domain.model.TrustedContact
import com.example.domain.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class UserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google before accessing cloud data.")
        }
        return uid
    }

    /**
     * Ensures a single profile document exists at /users/{uid} without creating duplicates on re-login.
     */
    suspend fun ensureUserProfile(
        firebaseUser: FirebaseUser,
        preferredLanguage: String,
        themeMode: String
    ): Result<UserProfile> {
        val uid = firebaseUser.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                Result.success(existing ?: UserProfile(docId = uid, userId = uid))
            } else {
                val safeName = (firebaseUser.displayName?.trim().takeIf { !it.isNullOrBlank() } ?: "Kavach User").take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to firebaseUser.email?.trim()?.take(160),
                    "photoUrl" to firebaseUser.photoUrl?.toString()?.take(500),
                    "preferredLanguage" to preferredLanguage,
                    "themeMode" to themeMode,
                    "onboardingCompleted" to true,
                    "notifyFamilyInvites" to true,
                    "notifyFamilyAlerts" to true,
                    "notifyLearningReminders" to false,
                    "notifyProductUpdates" to false,
                    "consentSaveScanMetadata" to true,
                    "consentCloudAiAnalysis" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
                Result.success(
                    UserProfile(
                        docId = uid,
                        userId = uid,
                        displayName = safeName,
                        email = firebaseUser.email,
                        photoUrl = firebaseUser.photoUrl?.toString(),
                        preferredLanguage = preferredLanguage,
                        themeMode = themeMode,
                        onboardingCompleted = true
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        val path = "users/$uid"
        return try {
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncSettingsDocument(
        language: String,
        theme: String,
        notifyFamilyInvites: Boolean,
        notifyFamilyAlerts: Boolean,
        notifyLearningReminders: Boolean,
        notifyProductUpdates: Boolean,
        consentSaveMetadata: Boolean,
        consentAiExplainer: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        val path = "users/$uid/settings/preferences"
        return try {
            val payload = mapOf(
                "language" to language,
                "theme" to theme,
                "notifyFamilyInvites" to notifyFamilyInvites,
                "notifyFamilyAlerts" to notifyFamilyAlerts,
                "notifyLearningReminders" to notifyLearningReminders,
                "notifyProductUpdates" to notifyProductUpdates,
                "consentSaveMetadata" to consentSaveMetadata,
                "consentAiExplainer" to consentAiExplainer,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("settings").document("preferences")
                .set(payload).await()
            updateProfileFields(
                mapOf(
                    "preferredLanguage" to language,
                    "themeMode" to theme,
                    "notifyFamilyInvites" to notifyFamilyInvites,
                    "notifyFamilyAlerts" to notifyFamilyAlerts,
                    "notifyLearningReminders" to notifyLearningReminders,
                    "notifyProductUpdates" to notifyProductUpdates,
                    "consentSaveScanMetadata" to consentSaveMetadata,
                    "consentCloudAiAnalysis" to consentAiExplainer
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Records ONLY privacy-conscious metadata (never original message text or screenshots).
     */
    suspend fun recordScanMetadata(
        category: AssessmentCategory,
        indicatorCodes: List<String>,
        sourceType: ScanSourceType,
        language: String,
        usedAi: Boolean,
        title: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in."))
        val docRef = db.collection("users").document(uid).collection("checks").document()
        return try {
            val payload = mapOf(
                "category" to category.name,
                "detectedIndicatorTypes" to indicatorCodes.take(20),
                "sourceType" to sourceType.name,
                "language" to language,
                "analysisMode" to if (usedAi) "LOCAL_AND_AI" else "LOCAL",
                "title" to title?.trim()?.take(120)?.takeIf { it.isNotBlank() },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeScanHistory(userId: String, limitCount: Long = 50): Flow<List<ScanCheckRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/checks"
        emitAll(
            db.collection("users").document(userId).collection("checks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ScanCheckRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun clearScanHistory(): Result<Int> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid/checks"
        return try {
            val docs = db.collection("users").document(uid).collection("checks").get().await().documents
            docs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(docs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeTrustedContacts(userId: String): Flow<List<TrustedContact>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/trustedContacts"
        emitAll(
            db.collection("users").document(userId).collection("trustedContacts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TrustedContact::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName.lowercase() }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun saveTrustedContact(
        contactId: String?,
        displayName: String,
        relationship: String?,
        contactInfo: String?,
        shareEmergencyAlerts: Boolean,
        shareScamWarnings: Boolean
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val cleanName = displayName.trim().take(80)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Contact name is required."))
        }
        val collection = db.collection("users").document(uid).collection("trustedContacts")
        val docRef = if (contactId.isNullOrBlank()) collection.document() else collection.document(contactId)
        return try {
            if (contactId.isNullOrBlank()) {
                val payload = mapOf(
                    "displayName" to cleanName,
                    "relationship" to relationship?.trim()?.take(40)?.takeIf { it.isNotBlank() },
                    "contactInfo" to contactInfo?.trim()?.take(100)?.takeIf { it.isNotBlank() },
                    "shareEmergencyAlerts" to shareEmergencyAlerts,
                    "shareScamWarnings" to shareScamWarnings,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to cleanName,
                    "relationship" to (relationship?.trim()?.take(40)?.takeIf { it.isNotBlank() }),
                    "contactInfo" to (contactInfo?.trim()?.take(100)?.takeIf { it.isNotBlank() }),
                    "shareEmergencyAlerts" to shareEmergencyAlerts,
                    "shareScamWarnings" to shareScamWarnings,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteTrustedContact(contactId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid/trustedContacts/$contactId"
        return try {
            db.collection("users").document(uid)
                .collection("trustedContacts").document(contactId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeLearningProgress(userId: String): Flow<Map<String, LearningProgressRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyMap())
            return@flow
        }
        val path = "users/$userId/learningProgress"
        emitAll(
            db.collection("users").document(userId).collection("learningProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LearningProgressRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.moduleId.ifBlank { it.docId } }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun saveLearningProgress(
        moduleId: String,
        completed: Boolean,
        progress: Int,
        quizScore: Int?
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val path = "users/$uid/learningProgress/$moduleId"
        return try {
            val status = when {
                completed -> "COMPLETED"
                progress > 0 -> "IN_PROGRESS"
                else -> "NOT_STARTED"
            }
            val payload = mapOf(
                "moduleId" to moduleId,
                "completionStatus" to status,
                "progress" to progress.coerceIn(0, 100),
                "quizScore" to quizScore?.coerceIn(0, 100),
                "completedAt" to if (completed) FieldValue.serverTimestamp() else null,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("users").document(uid)
                .collection("learningProgress").document(moduleId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Exports all user-owned Firestore data into a readable JSON document for user download/sharing.
     */
    suspend fun exportUserDataAsJson(): Result<String> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val userDoc = db.collection("users").document(uid).get().await()
            val checks = db.collection("users").document(uid).collection("checks").get().await().documents
            val contacts = db.collection("users").document(uid).collection("trustedContacts").get().await().documents
            val progress = db.collection("users").document(uid).collection("learningProgress").get().await().documents
            val settings = db.collection("users").document(uid).collection("settings").get().await().documents

            val root = JSONObject().apply {
                put("exportedBy", "Kavach — Family Scam Shield")
                put("exportedAt", formatIsoUtc(Date()))
                put("userId", uid)
                put("note", "Raw message text and screenshots are never stored in Firestore by default.")
                put("profile", mapToJsonObject(userDoc.data))
                put("checksMetadata", JSONArray(checks.map { mapToJsonObject(it.data) }))
                put("trustedContacts", JSONArray(contacts.map { mapToJsonObject(it.data) }))
                put("learningProgress", JSONArray(progress.map { mapToJsonObject(it.data) }))
                put("settings", JSONArray(settings.map { mapToJsonObject(it.data) }))
            }
            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid")
            Result.failure(e)
        }
    }

    /**
     * Deletes user subcollections, family memberships/solo families, user profile document,
     * and Firebase Auth account. Checks sign-in freshness BEFORE deleting Firestore records
     * so users never lose data when Firebase Auth requires recent re-authentication.
     */
    suspend fun deleteAccountAndData(familyRepository: FamilyRepository): Result<String> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in."))
        val uid = user.uid
        val lastSignInMs = user.metadata?.lastSignInTimestamp ?: 0L
        val ageMs = System.currentTimeMillis() - lastSignInMs
        if (lastSignInMs == 0L || ageMs > 4 * 60 * 1000L) {
            return Result.failure(
                IllegalStateException(
                    "For your security, please sign out, sign back in with Google, and then confirm account deletion within 4 minutes. No data was deleted yet."
                )
            )
        }
        return try {
            // 1. Leave or delete families cleanly
            familyRepository.cleanupUserFamiliesOnAccountDelete(uid)

            // 2. Delete all private subcollections
            val subcollections = listOf(
                "checks", "trustedContacts", "learningProgress", "settings", "notificationTokens"
            )
            for (sub in subcollections) {
                val docs = db.collection("users").document(uid).collection(sub).get().await().documents
                docs.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }

            // 3. Delete root user profile doc
            db.collection("users").document(uid).delete().await()

            // 4. Delete Firebase Auth account
            user.delete().await()
            Result.success("Your Kavach cloud profile, subcollections, and Firebase Auth account have been deleted.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Result.failure(
                IllegalStateException(
                    "Your cloud records were removed, but removing your Google login link requires a fresh sign-in. Please sign in again and tap Delete Account."
                )
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    private fun mapToJsonObject(data: Map<String, Any>?): JSONObject {
        val obj = JSONObject()
        if (data == null) return obj
        for ((key, value) in data) {
            obj.put(key, toJsonValue(value))
        }
        return obj
    }

    private fun toJsonValue(value: Any?): Any {
        return when (value) {
            null -> JSONObject.NULL
            is Boolean, is Int, is Long, is Double, is Float, is String -> value
            is Timestamp -> formatIsoUtc(value.toDate())
            is Date -> formatIsoUtc(value)
            is List<*> -> JSONArray(value.map { toJsonValue(it) })
            is Map<*, *> -> {
                val nested = JSONObject()
                value.forEach { (k, v) -> if (k != null) nested.put(k.toString(), toJsonValue(v)) }
                nested
            }
            else -> value.toString()
        }
    }

    private fun formatIsoUtc(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(date)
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
