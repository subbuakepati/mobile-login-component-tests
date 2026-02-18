package com.example.login

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = false,

    val isLoading: Boolean = false,
    val failureCount: Int = 0,

    val isLockedOut: Boolean = false,
    val lockoutSecondsRemaining: Int = 0,

    val isOffline: Boolean = false,
    val errorMessage: String? = null
) {
    val isEmailValid: Boolean get() =
        Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").matches(email)
    val isPasswordValid: Boolean get() = password.length >= 6

    val canSubmit: Boolean get() =
        !isLoading && !isOffline && !isLockedOut && isEmailValid && isPasswordValid
}
