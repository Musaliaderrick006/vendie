package com.musalia.vendie.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.repository.BusinessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class BusinessOnboardingViewModel(
    private val businessRepository: BusinessRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun createBusiness(
        ownerId: String,
        name: String,
        category: String,
        description: String?,
        country: String,
        currencyCode: String,
        locationLabel: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.value = OnboardingUiState(isSaving = true)
            when (
                val res = businessRepository.createBusiness(
                    ownerId = ownerId,
                    name = name,
                    category = category,
                    description = description,
                    country = country,
                    currencyCode = currencyCode,
                    locationLabel = locationLabel
                )
            ) {
                is AppResult.Success -> {
                    _uiState.value = OnboardingUiState(isSaving = false)
                    onSuccess()
                }
                is AppResult.Error -> _uiState.value = OnboardingUiState(isSaving = false, errorMessage = res.message)
            }
        }
    }
}