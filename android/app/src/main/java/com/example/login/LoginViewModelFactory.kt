package com.example.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class LoginViewModelFactory(
    private val authRepository: AuthRepository,
    private val networkMonitor: NetworkMonitor,
    private val dispatcherProvider: DispatcherProvider = DefaultDispatcherProvider
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return LoginViewModel(authRepository, networkMonitor, dispatcherProvider) as T
    }
}
