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
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val isLoggingOut: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _displayName = MutableStateFlow("")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private var hasPreparedSession = false

    init {
        viewModelScope.launch {
            authRepository.currentUserIdFlow().collect { userId ->
                if (userId.isEmpty()) {
                    _displayName.value = ""
                    _email.value = ""
                } else {
                    _displayName.value = authRepository.resolveDisplayName()
                    _email.value = authRepository.getCurrentUser()?.email ?: ""
                }
            }
        }
    }

    suspend fun awaitAuthReady() {
        authRepository.awaitAuthReady()
    }

    /** Fast path for cold start: restore session and local user only; sync runs in background. */
    suspend fun prepareSessionIfNeeded() {
        authRepository.ensureSessionRestored()
        authRepository.awaitUserIdForRoomQueries()
        authRepository.syncLocalUserIfLoggedIn()
        if (authRepository.hasActiveSession()) {
            _displayName.value = authRepository.resolveDisplayName()
            _email.value = authRepository.getCurrentUser()?.email ?: ""
        }
        if (!hasPreparedSession && authRepository.hasActiveSession()) {
            authRepository.scheduleBackgroundDataSync()
            hasPreparedSession = true
        }
    }

    fun isUserLoggedIn(): Boolean = authRepository.hasActiveSession()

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

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, saveSuccess = false)
            val result = authRepository.updateDisplayName(newName)
            result.fold(
                onSuccess = {
                    _displayName.value = newName
                    _uiState.value = _uiState.value.copy(isSaving = false, saveSuccess = true)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = e.message ?: "Failed to update display name"
                    )
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        if (_uiState.value.isLoggingOut) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoggingOut = true)
            try {
                authRepository.logout()
                hasPreparedSession = false
                _uiState.value = AuthUiState()
                onLoggedOut()
            } finally {
                _uiState.value = _uiState.value.copy(isLoggingOut = false)
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            authRepository.signInWithGoogle(idToken).fold(
                onSuccess = {
                    _displayName.value = authRepository.resolveDisplayName()
                    _email.value = authRepository.getCurrentUser()?.email ?: ""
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