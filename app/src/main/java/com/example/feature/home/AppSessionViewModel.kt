package com.example.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppThemeMode
import com.example.core.network.ConnectivityObserver
import com.example.data.repository.FamilyRepository
import com.example.data.repository.LocalAppPreferences
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.UserRepository
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.LearningProgressRecord
import com.example.domain.model.ScanCheckRecord
import com.example.domain.model.ScanSourceType
import com.example.domain.model.TrustedContact
import com.example.domain.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Session-scoped ViewModel keyed by currentUserId (or "guest").
 * Only attaches Firestore listeners when authenticated with a non-blank UID.
 */
class AppSessionViewModel(
    val currentUserId: String?,
    private val preferencesRepository: PreferencesRepository,
    private val userRepository: UserRepository,
    private val familyRepository: FamilyRepository,
    connectivityObserver: ConnectivityObserver
) : ViewModel() {

    val preferences: StateFlow<LocalAppPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = LocalAppPreferences()
        )

    val isOnline: StateFlow<Boolean> = connectivityObserver.observeIsOnline()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = connectivityObserver.isCurrentlyOnline()
        )

    private val _sessionError = MutableStateFlow<String?>(null)
    val sessionError: StateFlow<String?> = _sessionError.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val userProfile: StateFlow<UserProfile?> = if (currentUserId.isNullOrBlank()) {
        flowOf(null)
    } else {
        userRepository.observeProfile(currentUserId)
            .catch { error ->
                unwrapAndReport(error, "Unable to sync your profile.")
                emit(null)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val scanHistory: StateFlow<List<ScanCheckRecord>> = if (currentUserId.isNullOrBlank()) {
        flowOf(emptyList())
    } else {
        userRepository.observeScanHistory(currentUserId)
            .catch { error ->
                unwrapAndReport(error, "Unable to load activity history.")
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val trustedContacts: StateFlow<List<TrustedContact>> = if (currentUserId.isNullOrBlank()) {
        flowOf(emptyList())
    } else {
        userRepository.observeTrustedContacts(currentUserId)
            .catch { error ->
                unwrapAndReport(error, "Unable to load trusted contacts.")
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val learningProgress: StateFlow<Map<String, LearningProgressRecord>> = if (currentUserId.isNullOrBlank()) {
        flowOf(emptyMap())
    } else {
        userRepository.observeLearningProgress(currentUserId)
            .catch { error ->
                unwrapAndReport(error, "Unable to load learning progress.")
                emit(emptyMap())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val _exportedJson = MutableStateFlow<String?>(null)
    val exportedJson: StateFlow<String?> = _exportedJson.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun ensureCloudProfile(firebaseUser: FirebaseUser) {
        viewModelScope.launch {
            val prefs = preferences.value
            val result = userRepository.ensureUserProfile(
                firebaseUser = firebaseUser,
                preferredLanguage = prefs.language.code,
                themeMode = prefs.themeMode.code
            )
            result.onFailure {
                _sessionError.value = it.localizedMessage ?: "Failed to initialize cloud profile."
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
            if (!currentUserId.isNullOrBlank()) {
                val p = preferences.value
                userRepository.syncSettingsDocument(
                    language = language.code,
                    theme = p.themeMode.code,
                    notifyFamilyInvites = p.notifyFamilyInvites,
                    notifyFamilyAlerts = p.notifyFamilyAlerts,
                    notifyLearningReminders = p.notifyLearningReminders,
                    notifyProductUpdates = p.notifyProductUpdates,
                    consentSaveMetadata = p.consentSaveScanMetadata,
                    consentAiExplainer = p.consentCloudAiAnalysis
                )
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
            if (!currentUserId.isNullOrBlank()) {
                val p = preferences.value
                userRepository.syncSettingsDocument(
                    language = p.language.code,
                    theme = mode.code,
                    notifyFamilyInvites = p.notifyFamilyInvites,
                    notifyFamilyAlerts = p.notifyFamilyAlerts,
                    notifyLearningReminders = p.notifyLearningReminders,
                    notifyProductUpdates = p.notifyProductUpdates,
                    consentSaveMetadata = p.consentSaveScanMetadata,
                    consentAiExplainer = p.consentCloudAiAnalysis
                )
            }
        }
    }

    fun setSimpleMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSimpleMode(enabled)
        }
    }

    fun setCustomPanicPhrase(phrase: String) {
        viewModelScope.launch {
            preferencesRepository.setCustomPanicPhrase(phrase)
            _statusBanner.value = if (phrase.isBlank()) {
                "Custom panic phrase cleared. Built-in phrases remain active."
            } else {
                "Custom panic phrase saved."
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
        }
    }

    fun enterGuestMode() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(true)
            preferencesRepository.setGuestMode(true)
        }
    }

    fun exitGuestMode() {
        viewModelScope.launch {
            preferencesRepository.setGuestMode(false)
        }
    }

    fun updateDisplayName(newName: String, onDone: (Boolean) -> Unit) {
        val clean = newName.trim().take(80)
        if (clean.isBlank()) {
            _sessionError.value = "Display name cannot be empty."
            onDone(false)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = userRepository.updateProfileFields(mapOf("displayName" to clean))
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _statusBanner.value = "Profile updated."
                    onDone(true)
                },
                onFailure = {
                    _sessionError.value = it.localizedMessage ?: "Failed to update profile."
                    onDone(false)
                }
            )
        }
    }

    fun updateNotificationPrefs(
        familyInvites: Boolean,
        familyAlerts: Boolean,
        learningReminders: Boolean,
        productUpdates: Boolean
    ) {
        viewModelScope.launch {
            preferencesRepository.setNotificationPreferences(
                familyInvites, familyAlerts, learningReminders, productUpdates
            )
            if (!currentUserId.isNullOrBlank()) {
                val p = preferences.value
                userRepository.syncSettingsDocument(
                    language = p.language.code,
                    theme = p.themeMode.code,
                    notifyFamilyInvites = familyInvites,
                    notifyFamilyAlerts = familyAlerts,
                    notifyLearningReminders = learningReminders,
                    notifyProductUpdates = productUpdates,
                    consentSaveMetadata = p.consentSaveScanMetadata,
                    consentAiExplainer = p.consentCloudAiAnalysis
                )
            }
        }
    }

    fun updatePrivacyConsents(saveMetadata: Boolean, allowCloudAi: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPrivacyConsents(saveMetadata, allowCloudAi)
            if (!currentUserId.isNullOrBlank()) {
                val p = preferences.value
                userRepository.syncSettingsDocument(
                    language = p.language.code,
                    theme = p.themeMode.code,
                    notifyFamilyInvites = p.notifyFamilyInvites,
                    notifyFamilyAlerts = p.notifyFamilyAlerts,
                    notifyLearningReminders = p.notifyLearningReminders,
                    notifyProductUpdates = p.notifyProductUpdates,
                    consentSaveMetadata = saveMetadata,
                    consentAiExplainer = allowCloudAi
                )
            }
        }
    }

    fun recordScanMetadataIfConsented(
        category: AssessmentCategory,
        indicatorCodes: List<String>,
        sourceType: ScanSourceType,
        usedAi: Boolean,
        title: String?
    ) {
        val prefs = preferences.value
        if (currentUserId.isNullOrBlank() || !prefs.consentSaveScanMetadata) return
        viewModelScope.launch {
            userRepository.recordScanMetadata(
                category = category,
                indicatorCodes = indicatorCodes,
                sourceType = sourceType,
                language = prefs.language.code,
                usedAi = usedAi,
                title = title
            )
        }
    }

    fun clearHistory() {
        if (currentUserId.isNullOrBlank()) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = userRepository.clearScanHistory()
            _isBusy.value = false
            res.fold(
                onSuccess = { count -> _statusBanner.value = "Cleared $count activity record(s)." },
                onFailure = { _sessionError.value = it.localizedMessage ?: "Failed to clear history." }
            )
        }
    }

    fun saveTrustedContact(
        contactId: String?,
        name: String,
        relationship: String?,
        contactInfo: String?,
        shareEmergency: Boolean,
        shareScamWarnings: Boolean,
        onDone: (Boolean) -> Unit
    ) {
        if (currentUserId.isNullOrBlank()) {
            _sessionError.value = "Sign in with Google to save trusted contacts."
            onDone(false)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = userRepository.saveTrustedContact(
                contactId, name, relationship, contactInfo, shareEmergency, shareScamWarnings
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _statusBanner.value = "Trusted contact saved."
                    onDone(true)
                },
                onFailure = {
                    _sessionError.value = it.localizedMessage ?: "Failed to save trusted contact."
                    onDone(false)
                }
            )
        }
    }

    fun deleteTrustedContact(contactId: String) {
        viewModelScope.launch {
            val res = userRepository.deleteTrustedContact(contactId)
            res.fold(
                onSuccess = { _statusBanner.value = "Trusted contact removed." },
                onFailure = { _sessionError.value = it.localizedMessage ?: "Failed to remove contact." }
            )
        }
    }

    fun saveAcademyProgress(moduleId: String, completed: Boolean, progress: Int, quizScore: Int?) {
        viewModelScope.launch {
            if (completed) {
                preferencesRepository.markLocalModuleCompleted(moduleId)
            }
            if (!currentUserId.isNullOrBlank()) {
                userRepository.saveLearningProgress(moduleId, completed, progress, quizScore)
            }
        }
    }

    fun exportUserData() {
        if (currentUserId.isNullOrBlank()) {
            _sessionError.value = "Sign in with Google to export cloud data."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = userRepository.exportUserDataAsJson()
            _isBusy.value = false
            res.fold(
                onSuccess = { json -> _exportedJson.value = json },
                onFailure = { _sessionError.value = it.localizedMessage ?: "Export failed." }
            )
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        if (currentUserId.isNullOrBlank()) return
        viewModelScope.launch {
            _isBusy.value = true
            val res = userRepository.deleteAccountAndData(familyRepository)
            _isBusy.value = false
            res.fold(
                onSuccess = { msg ->
                    preferencesRepository.clearAllLocal()
                    _statusBanner.value = msg
                    onDeleted()
                },
                onFailure = { err ->
                    _sessionError.value = err.localizedMessage
                        ?: "Account deletion requires recent sign-in. Please sign out, sign back in with Google, and try again."
                }
            )
        }
    }

    fun clearBanners() {
        _sessionError.value = null
        _statusBanner.value = null
    }

    private fun unwrapAndReport(error: Throwable, fallbackMessage: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        _sessionError.value = root.localizedMessage ?: fallbackMessage
    }
}
