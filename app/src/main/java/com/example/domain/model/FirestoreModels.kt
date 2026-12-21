package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val preferredLanguage: String = "en",
    val themeMode: String = "system",
    val onboardingCompleted: Boolean = false,
    val notifyFamilyInvites: Boolean = true,
    val notifyFamilyAlerts: Boolean = true,
    val notifyLearningReminders: Boolean = false,
    val notifyProductUpdates: Boolean = false,
    val consentSaveScanMetadata: Boolean = true,
    val consentCloudAiAnalysis: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ScanCheckRecord(
    @DocumentId val checkId: String = "",
    val category: String = AssessmentCategory.NOT_ENOUGH_TO_ASSESS.name,
    val detectedIndicatorTypes: List<String> = emptyList(),
    val sourceType: String = ScanSourceType.MESSAGE.name,
    val language: String = "en",
    val analysisMode: String = "LOCAL",
    val title: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrustedContact(
    @DocumentId val contactId: String = "",
    val displayName: String = "",
    val relationship: String? = null,
    val contactInfo: String? = null,
    val shareEmergencyAlerts: Boolean = true,
    val shareScamWarnings: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearningProgressRecord(
    @DocumentId val docId: String = "",
    val moduleId: String = "",
    val completionStatus: String = "NOT_STARTED",
    val progress: Long = 0L,
    val quizScore: Long? = null,
    @ServerTimestamp val completedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyCircle(
    @DocumentId val familyId: String = "",
    val name: String = "",
    val createdBy: String = "",
    val memberUids: List<String> = emptyList(),
    val adminUids: List<String> = emptyList(),
    val lastAcceptedInvitationId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyMember(
    @DocumentId val docId: String = "",
    val uid: String = "",
    val displayName: String = "",
    val role: String = "MEMBER",
    val membershipStatus: String = "ACTIVE",
    val shareAlertsEnabled: Boolean = false,
    val shareEmergencyStatus: Boolean = false,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyInvitation(
    @DocumentId val invitationId: String = "",
    val familyId: String = "",
    val familyName: String = "",
    val invitedByUid: String = "",
    val invitedByName: String = "",
    val inviteeEmail: String = "",
    val status: String = "PENDING",
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyAlert(
    @DocumentId val alertId: String = "",
    val familyId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val category: String = "PAUSE_AND_VERIFY",
    val summary: String = "",
    val visibleToUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AcademyQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AcademyModule(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val readMinutes: Int,
    val shortLesson: String,
    val simpleExplanation: String,
    val exampleScam: String,
    val warningSigns: List<String>,
    val safeActions: List<String>,
    val quiz: List<AcademyQuestion>
)
