package com.musalia.vendie.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musalia.vendie.core.common.AppResult
import com.musalia.vendie.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthMode {
    WELCOME,
    LOGIN,
    SIGN_UP,
    RECOVER
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.WELCOME,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun setMode(mode: AuthMode) {
        _uiState.value = AuthUiState(mode = mode)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            when (val res = authRepository.login(email, password)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(isBusy = false)
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isBusy = false, errorMessage = res.message)
            }
        }
    }

    fun register(fullName: String, email: String, phone: String?, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            when (val res = authRepository.register(fullName, email, phone, password)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(isBusy = false)
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isBusy = false, errorMessage = res.message)
            }
        }
    }

    fun resetPassword(email: String, phone: String?, newPassword: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            when (val res = authRepository.resetPassword(email, phone, newPassword)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(
                    isBusy = false,
                    mode = AuthMode.LOGIN,
                    infoMessage = "Password updated locally. Sign in with your new password."
                )
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isBusy = false, errorMessage = res.message)
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState(mode = AuthMode.LOGIN)
    }
}