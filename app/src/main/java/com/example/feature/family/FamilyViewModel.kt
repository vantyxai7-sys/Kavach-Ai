package com.example.feature.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.FamilyRepository
import com.example.domain.model.FamilyAlert
import com.example.domain.model.FamilyCircle
import com.example.domain.model.FamilyInvitation
import com.example.domain.model.FamilyMember
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FamilyViewModel(
    val currentUserId: String?,
    private val familyRepository: FamilyRepository
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val families: StateFlow<List<FamilyCircle>> = if (currentUserId.isNullOrBlank()) {
        flowOf(emptyList())
    } else {
        familyRepository.observeMyFamilies(currentUserId)
            .catch { error ->
                unwrapAndReport(error, "Unable to load Family Circle.")
                emit(emptyList())
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _selectedFamilyId = MutableStateFlow<String?>(null)
    val selectedFamilyId: StateFlow<String?> = _selectedFamilyId.asStateFlow()

    private val _members = MutableStateFlow<List<FamilyMember>>(emptyList())
    val members: StateFlow<List<FamilyMember>> = _members.asStateFlow()

    private val _sentInvitations = MutableStateFlow<List<FamilyInvitation>>(emptyList())
    val sentInvitations: StateFlow<List<FamilyInvitation>> = _sentInvitations.asStateFlow()

    private val _latestInviteCode = MutableStateFlow<String?>(null)
    val latestInviteCode: StateFlow<String?> = _latestInviteCode.asStateFlow()

    private val _lookedUpInvitation = MutableStateFlow<FamilyInvitation?>(null)
    val lookedUpInvitation: StateFlow<FamilyInvitation?> = _lookedUpInvitation.asStateFlow()

    val activeAlerts: StateFlow<List<FamilyAlert>> = _selectedFamilyId
        .flatMapLatest { famId ->
            if (famId.isNullOrBlank() || currentUserId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                familyRepository.observeFamilyAlerts(famId, currentUserId)
                    .catch { error ->
                        unwrapAndReport(error, "Unable to load family alerts.")
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun selectFamily(family: FamilyCircle) {
        _selectedFamilyId.value = family.familyId
        refreshMembers(family)
        if (!currentUserId.isNullOrBlank()) {
            refreshSentInvitations(family.familyId, currentUserId)
        }
    }

    fun refreshMembers(family: FamilyCircle) {
        viewModelScope.launch {
            val res = familyRepository.fetchFamilyMembers(family)
            res.fold(
                onSuccess = { _members.value = it },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Failed to load members." }
            )
        }
    }

    private fun refreshSentInvitations(familyId: String, uid: String) {
        viewModelScope.launch {
            val res = familyRepository.listSentInvitations(familyId, uid)
            res.onSuccess { _sentInvitations.value = it }
        }
    }

    fun createFamily(name: String, onCreated: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = familyRepository.createFamily(name)
            _isBusy.value = false
            res.fold(
                onSuccess = { famId ->
                    _selectedFamilyId.value = famId
                    _statusMessage.value = "Family Circle created."
                    onCreated()
                },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Could not create family." }
            )
        }
    }

    fun sendInvitation(family: FamilyCircle, inviteeEmail: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = familyRepository.createInvitation(family, inviteeEmail)
            _isBusy.value = false
            res.fold(
                onSuccess = { (_, code) ->
                    _latestInviteCode.value = code
                    _statusMessage.value = "Invitation created. Share the Invite Code securely with your family member."
                    if (!currentUserId.isNullOrBlank()) {
                        refreshSentInvitations(family.familyId, currentUserId)
                    }
                },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Failed to create invitation." }
            )
        }
    }

    fun lookupInviteCode(code: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _lookedUpInvitation.value = null
            val res = familyRepository.lookupInvitationByCode(code)
            _isBusy.value = false
            res.fold(
                onSuccess = { _lookedUpInvitation.value = it },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Invitation lookup failed." }
            )
        }
    }

    fun acceptInvitation(invitation: FamilyInvitation, onAccepted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = familyRepository.acceptInvitation(invitation)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _lookedUpInvitation.value = null
                    _statusMessage.value = "You joined ${invitation.familyName}. Alert sharing starts OFF until you choose to enable it."
                    onAccepted()
                },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Failed to accept invitation." }
            )
        }
    }

    fun declineInvitation(invitation: FamilyInvitation) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = familyRepository.declineInvitation(invitation)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _lookedUpInvitation.value = null
                    _statusMessage.value = "Invitation declined."
                },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Failed to decline invitation." }
            )
        }
    }

    fun updateMyPermissions(
        family: FamilyCircle,
        shareAlertsEnabled: Boolean,
        shareEmergencyStatus: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = familyRepository.updateMySharingPermissions(
                family.familyId, shareAlertsEnabled, shareEmergencyStatus
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Your sharing preferences were updated."
                    refreshMembers(family)
                },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Failed to update permissions." }
            )
        }
    }

    fun removeMember(family: FamilyCircle, targetUid: String, onRemoved: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = familyRepository.removeMember(family, targetUid)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Member removed from Family Circle."
                    onRemoved()
                },
                onFailure = { _errorMessage.value = it.localizedMessage ?: "Failed to remove member." }
            )
        }
    }

    fun postSafetyAlert(family: FamilyCircle, category: String, summary: String, onPosted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = familyRepository.postConsentApprovedAlert(family, category, summary)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = "Safety alert shared with consenting family members."
                    onPosted()
                },
                onFailure = {
                    _errorMessage.value = it.localizedMessage
                        ?: "Enable your own 'Share Safety Alerts' consent first to post alerts."
                }
            )
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _statusMessage.value = null
    }

    private fun unwrapAndReport(error: Throwable, fallback: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        _errorMessage.value = root.localizedMessage ?: fallback
    }
}
