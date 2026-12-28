package com.musalia.vendie.feature.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.model.WorkItemCompletionPolicy
import com.musalia.vendie.domain.model.WorkItemKind
import com.musalia.vendie.domain.model.WorkItemStatus
import com.musalia.vendie.domain.model.WorkItemTransitions
import com.musalia.vendie.domain.repository.WorkItemRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WorkItemsViewModel(
    private val workItemRepository: WorkItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkItemsUiState())
    val uiState: StateFlow<WorkItemsUiState> = _uiState.asStateFlow()

    private var activeBusinessId: String? = null
    private var observeJob: Job? = null

    fun bindBusiness(businessId: String) {
        if (activeBusinessId == businessId) return
        activeBusinessId = businessId
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            workItemRepository.observeWorkItems(businessId).collect { list ->
                _uiState.update { it.copy(items = list) }
            }
        }
    }

    fun selectKind(kind: WorkItemKind?) {
        _uiState.update { it.copy(selectedKind = kind, errorMessage = null, statusMessage = null) }
    }

    fun createWorkItem(
        kind: WorkItemKind,
        title: String,
        customerName: String?,
        estimatedAmountCents: Long?,
        scheduledAtEpochMs: Long?,
        onSuccess: () -> Unit
    ) {
        val bizId = activeBusinessId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, statusMessage = null) }
            when (val res = workItemRepository.createWorkItem(
                businessId = bizId,
                kind = kind,
                title = title,
                customerName = customerName,
                estimatedAmountCents = estimatedAmountCents,
                scheduledAtEpochMs = scheduledAtEpochMs
            )) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, statusMessage = "Item added.") }
                    onSuccess()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun advanceStatus(workItemId: String, currentStatus: WorkItemStatus) {
        val bizId = activeBusinessId ?: return
        val next = WorkItemTransitions.nextStatus(currentStatus) ?: return
        val title = _uiState.value.items.firstOrNull { it.id == workItemId }?.title ?: workItemId
        viewModelScope.launch {
            _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
            runCatching {
                workItemRepository.updateStatus(bizId, workItemId, next)
            }.onSuccess {
                _uiState.update {
                    it.copy(statusMessage = WorkItemCompletionPolicy.completionMessage(title, next))
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(errorMessage = err.message ?: "Could not update work item status.")
                }
            }
        }
    }

    fun cancelWorkItem(workItemId: String) {
        val bizId = activeBusinessId ?: return
        viewModelScope.launch {
            workItemRepository.updateStatus(bizId, workItemId, WorkItemStatus.CANCELLED)
            _uiState.update { it.copy(statusMessage = "Cancelled.", errorMessage = null) }
        }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }
}