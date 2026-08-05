package com.example.sondra.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sondra.domain.repository.AccountLinkingRequiredException
import com.example.sondra.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val linkingRequired: Boolean = false,
    val pendingLinkEmail: String? = null,
    val pendingGoogleToken: String? = null,
    val resetDialogOpen: Boolean = false,
    val resetEmailSent: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.signInWithEmail(email, password)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, isAuthenticated = true)
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
            }
        }
    }

    fun signUpWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.signUpWithEmail(email, password)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, isAuthenticated = true)
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
            }
        }
    }

    fun signInWithGoogle(idToken: String, email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.signInWithGoogle(idToken)
            when {
                result.isSuccess -> _uiState.value = _uiState.value.copy(isLoading = false, isAuthenticated = true)
                result.exceptionOrNull() is AccountLinkingRequiredException -> {
                    val ex = result.exceptionOrNull() as AccountLinkingRequiredException
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        linkingRequired = true,
                        pendingLinkEmail = ex.email.ifBlank { email },
                        pendingGoogleToken = idToken
                    )
                }
                else -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
            }
        }
    }

    fun linkGoogleAccount(password: String) {
        val email = _uiState.value.pendingLinkEmail ?: return
        val idToken = _uiState.value.pendingGoogleToken ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.linkGoogleToExistingAccount(email, password, idToken)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, isAuthenticated = true, linkingRequired = false)
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
            }
        }
    }

    fun dismissLinking() {
        _uiState.value = _uiState.value.copy(linkingRequired = false, pendingLinkEmail = null, pendingGoogleToken = null, error = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun openResetDialog() {
        _uiState.value = _uiState.value.copy(resetDialogOpen = true, error = null, resetEmailSent = false)
    }

    fun dismissResetDialog() {
        _uiState.value = _uiState.value.copy(resetDialogOpen = false, error = null, resetEmailSent = false)
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.sendPasswordResetEmail(email)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isLoading = false, resetEmailSent = true)
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
            }
        }
    }
}
