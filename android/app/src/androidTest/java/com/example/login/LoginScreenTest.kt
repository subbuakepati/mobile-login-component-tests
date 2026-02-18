package com.example.login

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setLoginScreen(
        uiState: LoginUiState = LoginUiState(),
        onEmailChanged: (String) -> Unit = {},
        onPasswordChanged: (String) -> Unit = {},
        onRememberMeChanged: (Boolean) -> Unit = {},
        onLoginClicked: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            LoginScreen(
                uiState = uiState,
                onEmailChanged = onEmailChanged,
                onPasswordChanged = onPasswordChanged,
                onRememberMeChanged = onRememberMeChanged,
                onLoginClicked = onLoginClicked
            )
        }
    }

    @Test
    fun submitButtonDisabledWhenFieldsEmpty() {
        setLoginScreen()

        composeTestRule
            .onNodeWithContentDescription("Login button")
            .assertIsNotEnabled()
    }

    @Test
    fun submitButtonEnabledWithValidInput() {
        setLoginScreen(
            uiState = LoginUiState(
                email = "user@example.com",
                password = "password123"
            )
        )

        composeTestRule
            .onNodeWithContentDescription("Login button")
            .assertIsEnabled()
    }

    @Test
    fun loginButtonShowsLoadingIndicator() {
        setLoginScreen(
            uiState = LoginUiState(
                email = "user@example.com",
                password = "password123",
                isLoading = true
            )
        )

        composeTestRule
            .onNodeWithText("Login")
            .assertDoesNotExist()
    }

    @Test
    fun errorMessageDisplayed() {
        val errorMsg = "Invalid credentials"
        setLoginScreen(
            uiState = LoginUiState(errorMessage = errorMsg)
        )

        composeTestRule
            .onNodeWithText(errorMsg)
            .assertIsDisplayed()
    }

    @Test
    fun offlineMessageDisplayed() {
        setLoginScreen(
            uiState = LoginUiState(isOffline = true)
        )

        composeTestRule
            .onNodeWithText("Offline mode")
            .assertIsDisplayed()
    }

    @Test
    fun lockoutMessageDisplayed() {
        setLoginScreen(
            uiState = LoginUiState(isLockedOut = true, lockoutSecondsRemaining = 30)
        )

        composeTestRule
            .onNodeWithText("Locked out. Try again in 30s")
            .assertIsDisplayed()
    }

    @Test
    fun rememberMeCheckboxToggles() {
        var toggled = false
        setLoginScreen(
            onRememberMeChanged = { toggled = true }
        )

        composeTestRule
            .onNode(isToggleable())
            .performClick()

        assertTrue("Remember me callback should have fired", toggled)
    }

    @Test
    fun emailInputFiresCallback() {
        val state = mutableStateOf(LoginUiState())
        composeTestRule.setContent {
            LoginScreen(
                uiState = state.value,
                onEmailChanged = { state.value = state.value.copy(email = it) },
                onPasswordChanged = {},
                onRememberMeChanged = {},
                onLoginClicked = {}
            )
        }

        composeTestRule
            .onNodeWithContentDescription("Email address input")
            .performTextInput("user@example.com")

        assertEquals("user@example.com", state.value.email)
    }

    @Test
    fun passwordInputFiresCallback() {
        val state = mutableStateOf(LoginUiState())
        composeTestRule.setContent {
            LoginScreen(
                uiState = state.value,
                onEmailChanged = {},
                onPasswordChanged = { state.value = state.value.copy(password = it) },
                onRememberMeChanged = {},
                onLoginClicked = {}
            )
        }

        composeTestRule
            .onNodeWithContentDescription("Password input")
            .performTextInput("password123")

        assertEquals("password123", state.value.password)
    }

    @Test
    fun loginButtonClickFiresCallback() {
        var clicked = false
        setLoginScreen(
            uiState = LoginUiState(
                email = "user@example.com",
                password = "password123"
            ),
            onLoginClicked = { clicked = true }
        )

        composeTestRule
            .onNodeWithContentDescription("Login button")
            .performClick()

        assertTrue("Login callback should have fired", clicked)
    }
}
