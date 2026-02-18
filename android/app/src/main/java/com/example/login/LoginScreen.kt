package com.example.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onRememberMeChanged: (Boolean) -> Unit,
    onLoginClicked: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (uiState.isOffline) Text("Offline mode", color = MaterialTheme.colorScheme.error)
        if (uiState.isLockedOut) Text(
            "Locked out. Try again in ${uiState.lockoutSecondsRemaining}s",
            color = MaterialTheme.colorScheme.error
        )
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        OutlinedTextField(
            value = uiState.email,
            onValueChange = onEmailChanged,
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Email address input" }
        )

        OutlinedTextField(
            value = uiState.password,
            onValueChange = onPasswordChanged,
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Password input" }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Checkbox(checked = uiState.rememberMe, onCheckedChange = onRememberMeChanged)
            Text("Remember me")
        }

        Button(
            onClick = onLoginClicked,
            enabled = uiState.canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Login button" }
        ) {
            if (uiState.isLoading) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            else Text("Login")
        }
    }
}
