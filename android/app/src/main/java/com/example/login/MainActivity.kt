package com.example.login

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val repo = InMemoryAuthRepository()
            val network = FakeNetworkMonitor(initialOnline = true)
            val vm: LoginViewModel = viewModel(factory = LoginViewModelFactory(repo, network))

            LoginScreen(
                uiState = vm.uiState.collectAsState().value,
                onEmailChanged = vm::onEmailChanged,
                onPasswordChanged = vm::onPasswordChanged,
                onRememberMeChanged = vm::onRememberMeChanged,
                onLoginClicked = vm::onLoginClicked
            )
        }
    }
}
