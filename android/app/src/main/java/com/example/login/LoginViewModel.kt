package com.example.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

sealed interface LoginEvent {
    data object NavigateToHome : LoginEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val networkMonitor: NetworkMonitor,
    private val dispatcherProvider: DispatcherProvider = DefaultDispatcherProvider,
    private val lockoutSeconds: Int = DEFAULT_LOCKOUT_SECONDS,
    private val delayFn: suspend (Long) -> Unit = { ms -> delay(ms) }
) : ViewModel() {

    companion object {
        const val DEFAULT_LOCKOUT_SECONDS = 30
        const val MAX_FAILURES_BEFORE_LOCKOUT = 3
        const val LOCKOUT_TICK_MS = 1_000L
    }

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val eventsChannel = Channel<LoginEvent>(capacity = Channel.BUFFERED)
    val events: Flow<LoginEvent> = eventsChannel.receiveAsFlow()

    init {
        viewModelScope.launch(dispatcherProvider.main) {
            networkMonitor.isOnline.collect { online ->
                _uiState.update {
                    it.copy(
                        isOffline = !online,
                        errorMessage = if (!online) "You are offline. Please check your connection." else it.errorMessage
                    )
                }
            }
        }
    }

    fun onEmailChanged(v: String) = _uiState.update { it.copy(email = v.trim(), errorMessage = null) }
    fun onPasswordChanged(v: String) = _uiState.update { it.copy(password = v, errorMessage = null) }
    fun onRememberMeChanged(v: Boolean) = _uiState.update { it.copy(rememberMe = v) }

    fun onLoginClicked() {
        val state = _uiState.value

        if (state.isOffline) {
            _uiState.update { it.copy(errorMessage = "Offline: cannot login right now.") }
            return
        }

        if (!state.canSubmit) return

        viewModelScope.launch(dispatcherProvider.main) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = withContext(dispatcherProvider.io) {
                authRepository.login(state.email, state.password)
            }

            result.fold(
                onSuccess = { token ->
                    if (_uiState.value.rememberMe) {
                        try {
                            withContext(dispatcherProvider.io) { authRepository.persistToken(token) }
                        } catch (_: Exception) {
                            // Token persistence is best-effort; login still succeeds
                        }
                    }
                    _uiState.update { it.copy(isLoading = false, failureCount = 0) }
                    eventsChannel.trySend(LoginEvent.NavigateToHome)
                },
                onFailure = { error ->
                    val newCount = _uiState.value.failureCount + 1
                    val message = when (error) {
                        is IllegalArgumentException -> "Invalid email or password."
                        is IOException -> "Network error. Please try again."
                        else -> "Login failed. Please try again."
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            failureCount = newCount,
                            errorMessage = message
                        )
                    }
                    if (newCount >= MAX_FAILURES_BEFORE_LOCKOUT) startLockout()
                }
            )
        }
    }

    private fun startLockout() {
        viewModelScope.launch(dispatcherProvider.main) {
            _uiState.update { it.copy(isLockedOut = true, lockoutSecondsRemaining = lockoutSeconds) }
            for (sec in lockoutSeconds downTo 1) {
                delayFn(LOCKOUT_TICK_MS)
                _uiState.update { it.copy(lockoutSecondsRemaining = sec - 1) }
            }
            _uiState.update { it.copy(isLockedOut = false, lockoutSecondsRemaining = 0, failureCount = 0) }
        }
    }
}
