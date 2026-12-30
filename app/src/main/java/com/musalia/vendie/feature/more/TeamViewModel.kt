package com.musalia.vendie.feature.more

import com.musalia.vendie.core.common.tr
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.BusinessMemberDetail
import com.musalia.vendie.domain.model.BusinessRole
import com.musalia.vendie.domain.repository.TeamRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TeamUiState(
    val businessId: String? = null,
    val members: List<BusinessMemberDetail> = emptyList(),
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class TeamViewModel(
    private val teamRepository: TeamRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamUiState())
    val uiState: StateFlow<TeamUiState> = _uiState.asStateFlow()

    private var membersJob: Job? = null

    fun bindBusiness(businessId: String?) {
        if (_uiState.value.businessId == businessId) return
        membersJob?.cancel()
        if (businessId == null) {
            _uiState.value = TeamUiState()
            return
        }
        _uiState.value = TeamUiState(businessId = businessId)
        membersJob = viewModelScope.launch {
            teamRepository.observeMembers(businessId).collect { list ->
                _uiState.value = _uiState.value.copy(members = list)
            }
        }
    }

    fun addMember(email: String, role: BusinessRole, onSuccess: () -> Unit = {}) {
        val businessId = _uiState.value.businessId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, errorMessage = null, statusMessage = null)
            when (val res = teamRepository.addMemberByEmail(businessId, email, role)) {
                is AppResult.Success -> {
                    _uiState.value = _uiState.value.copy(isBusy = false, statusMessage = "Team member added")
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isBusy = false, errorMessage = res.message)
            }
        }
    }

    fun updateRole(member: BusinessMemberDetail, newRole: BusinessRole) {
        val businessId = _uiState.value.businessId ?: return
        viewModelScope.launch {
            when (val res = teamRepository.updateMemberRole(businessId, member.membershipId, member.role, newRole)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(statusMessage = tr("Updated {0} to {1}", member.fullName, tr(newRole.name)))
                is AppResult.Error -> _uiState.value = _uiState.value.copy(errorMessage = res.message)
            }
        }
    }

    fun removeMember(member: BusinessMemberDetail) {
        val businessId = _uiState.value.businessId ?: return
        viewModelScope.launch {
            when (val res = teamRepository.removeMember(businessId, member.membershipId, member.role)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(statusMessage = tr("Removed {0}", member.fullName))
                is AppResult.Error -> _uiState.value = _uiState.value.copy(errorMessage = res.message)
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, statusMessage = null)
    }
}