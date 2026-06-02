package com.group3.splurge.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.group3.splurge.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var hasPreparedSession = false

    suspend fun awaitAuthReady() {
        authRepository.awaitAuthReady()
    }

    /** Fast path for cold start: restore session and local user only; sync runs in background. */
    suspend fun prepareSessionIfNeeded() {
        authRepository.awaitAuthReady()
        authRepository.syncLocalUserIfLoggedIn()
        if (!hasPreparedSession && authRepository.getCurrentUser() != null) {
            authRepository.scheduleBackgroundDataSync()
            hasPreparedSession = true
        }
    }

    fun isUserLoggedIn(): Boolean {
        return authRepository.getCurrentUser() != null
    }

    fun login(emailOrUsername: String, password: String) {
        if (emailOrUsername.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email or username cannot be empty")
            return
        }
        if (password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Password cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = authRepository.login(emailOrUsername, password)
            result.fold(
                onSuccess = {
                    _uiState.value = AuthUiState(isSuccess = true)
                },
                onFailure = { e ->
                    _uiState.value = AuthUiState(errorMessage = e.message ?: "Login failed")
                }
            )
        }
    }

    fun register(email: String, password: String, displayName: String) {
        if (displayName.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Name cannot be empty")
            return
        }
        if (!validateInputs(email, password)) return

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = authRepository.register(email, password, displayName)
            result.fold(
                onSuccess = {
                    _uiState.value = AuthUiState(isSuccess = true)
                },
                onFailure = { e ->
                    _uiState.value = AuthUiState(errorMessage = e.message ?: "Registration failed")
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            hasPreparedSession = false
            _uiState.value = AuthUiState()
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            authRepository.signInWithGoogle(idToken).fold(
                onSuccess = {
                    _uiState.value = AuthUiState(isSuccess = true)
                },
                onFailure = { e ->
                    _uiState.value = AuthUiState(
                        errorMessage = e.message ?: "Google sign-in failed"
                    )
                }
            )
        }
    }

    fun reportError(message: String) {
        _uiState.value = AuthUiState(errorMessage = message)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email cannot be empty")
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.value = AuthUiState(errorMessage = "Invalid email address")
            return false
        }
        if (password.length < 8) {
            _uiState.value = AuthUiState(errorMessage = "Password must be at least 8 characters")
            return false
        }
        if (!password.any { it in "!@#\$*" }) {
            _uiState.value = AuthUiState(errorMessage = "Password must contain at least one symbol (!@#\$)")
            return false
        }
        return true
    }
}