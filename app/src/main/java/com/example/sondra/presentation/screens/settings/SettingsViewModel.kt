package com.example.sondra.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sondra.domain.model.SubscriptionStatus
import com.example.sondra.domain.model.ThemeMode
import com.example.sondra.domain.repository.AuthRepository
import com.example.sondra.domain.repository.UserPreferencesRepository
import com.example.sondra.domain.usecase.subscription.GetSubscriptionStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val userEmail: String = "",
    val isSignedOut: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val subscriptionStatus: SubscriptionStatus? = null,
    val showDeleteAccountDialog: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val deleteAccountError: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val getSubscriptionStatusUseCase: GetSubscriptionStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(userEmail = authRepository.getCurrentUser()?.email ?: "")
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            getSubscriptionStatusUseCase().collect { status ->
                _uiState.update { it.copy(subscriptionStatus = status) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeMode(mode)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.update { it.copy(isSignedOut = true) }
        }
    }

    fun showDeleteAccountDialog() {
        _uiState.update { it.copy(showDeleteAccountDialog = true, deleteAccountError = null) }
    }

    fun dismissDeleteAccountDialog() {
        _uiState.update { it.copy(showDeleteAccountDialog = false, deleteAccountError = null) }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingAccount = true, deleteAccountError = null) }
            val result = authRepository.deleteAccount()
            if (result.isSuccess) {
                _uiState.update { it.copy(isDeletingAccount = false, showDeleteAccountDialog = false, isSignedOut = true) }
            } else {
                _uiState.update { it.copy(isDeletingAccount = false, deleteAccountError = result.exceptionOrNull()?.message ?: "Failed to delete account") }
            }
        }
    }
}
