package com.musalia.vendie.feature.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.repository.DirectoryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DirectoryViewModel(
    private val directoryRepository: DirectoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DirectoryUiState>(DirectoryUiState())
    val uiState: StateFlow<DirectoryUiState> = _uiState.asStateFlow()

    private var activeBusinessId: String? = null
    private var observeJob: Job? = null

    fun bindBusiness(businessId: String) {
        if (activeBusinessId == businessId) return
        activeBusinessId = businessId
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            combine(
                directoryRepository.observeCustomers(businessId),
                directoryRepository.observeSuppliers(businessId)
            ) { customers, suppliers -> customers to suppliers }
                .collect { (customers, suppliers) ->
                    _uiState.update { it.copy(customers = customers, suppliers = suppliers) }
                }
        }
    }

    fun selectTab(tab: DirectoryTab) {
        _uiState.update { it.copy(activeTab = tab, errorMessage = null, statusMessage = null) }
    }

    fun addCustomer(name: String, phone: String?, notes: String?, onSuccess: () -> Unit) {
        val bizId = activeBusinessId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, statusMessage = null) }
            when (val res = directoryRepository.addCustomer(bizId, name, phone, notes)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, statusMessage = "Customer saved.") }
                    onSuccess()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun addSupplier(name: String, phone: String?, supplyFocus: String?, notes: String?, onSuccess: () -> Unit) {
        val bizId = activeBusinessId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, statusMessage = null) }
            when (val res = directoryRepository.addSupplier(bizId, name, phone, supplyFocus, notes)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, statusMessage = "Supplier saved.") }
                    onSuccess()
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun updateCustomer(id: String, name: String, phone: String?, notes: String?, onSuccess: () -> Unit) {
        val bizId = activeBusinessId ?: return
        viewModelScope.launch {
            finishUpdate(directoryRepository.updateCustomer(bizId, id, name, phone, notes), onSuccess)
        }
    }

    fun updateSupplier(id: String, name: String, phone: String?, supplyFocus: String?, notes: String?, onSuccess: () -> Unit) {
        val bizId = activeBusinessId ?: return
        viewModelScope.launch {
            finishUpdate(directoryRepository.updateSupplier(bizId, id, name, phone, supplyFocus, notes), onSuccess)
        }
    }

    fun removeContact(id: String, isCustomer: Boolean, onSuccess: () -> Unit) {
        val bizId = activeBusinessId ?: return
        viewModelScope.launch {
            if (isCustomer) directoryRepository.removeCustomer(bizId, id)
            else directoryRepository.removeSupplier(bizId, id)
            _uiState.update { it.copy(statusMessage = "Removed.", errorMessage = null) }
            onSuccess()
        }
    }

    private fun finishUpdate(result: AppResult<Unit>, onSuccess: () -> Unit) {
        when (result) {
            is AppResult.Success -> {
                _uiState.update { it.copy(statusMessage = "Saved.", errorMessage = null) }
                onSuccess()
            }
            is AppResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
        }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(errorMessage = null, statusMessage = null) }
    }
}