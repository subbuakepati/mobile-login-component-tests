package com.example.login.robot

import app.cash.turbine.test
import com.example.login.*
import com.example.login.doubles.FakeAuthRepository
import com.example.login.doubles.TestNetworkMonitor
import com.example.login.fixtures.LoginTestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class LoginRobot(
    private val scope: TestScope,
    private val dispatcher: TestDispatcher
) {
    private var authRepository: AuthRepository = FakeAuthRepository()
    private var networkMonitor: TestNetworkMonitor = TestNetworkMonitor(true)
    private var lockoutSeconds: Int = LoginViewModel.DEFAULT_LOCKOUT_SECONDS

    private lateinit var vm: LoginViewModel

    private val dispatcherProvider = object : DispatcherProvider {
        override val main = dispatcher
        override val io = dispatcher
    }

    fun withAuth(repo: AuthRepository) = apply { this.authRepository = repo }

    fun withNetwork(online: Boolean) = apply { this.networkMonitor = TestNetworkMonitor(online) }

    fun withLockoutSeconds(seconds: Int) = apply { this.lockoutSeconds = seconds }

    fun build() = apply {
        vm = LoginViewModel(authRepository, networkMonitor, dispatcherProvider, lockoutSeconds)
    }

    // --- Actions ---

    fun enterEmail(email: String) = apply { vm.onEmailChanged(email) }

    fun enterPassword(password: String) = apply { vm.onPasswordChanged(password) }

    fun toggleRememberMe(enabled: Boolean) = apply { vm.onRememberMeChanged(enabled) }

    fun tapLogin() = apply { vm.onLoginClicked() }

    fun advanceUntilIdle() = apply { scope.advanceUntilIdle() }

    fun advanceTimeBy(ms: Long) = apply { scope.advanceTimeBy(ms) }

    fun enterValidCredentials() = apply {
        enterEmail(LoginTestData.VALID_EMAIL)
        enterPassword(LoginTestData.VALID_PASSWORD)
    }

    fun enterInvalidCredentials() = apply {
        enterEmail(LoginTestData.INVALID_EMAIL)
        enterPassword(LoginTestData.INVALID_PASSWORD)
    }

    fun failLoginTimes(times: Int) = apply {
        repeat(times) { tapLogin() }
    }

    // --- Assertions ---

    fun assertCanSubmit(expected: Boolean = true) = apply {
        assertEquals(expected, vm.uiState.value.canSubmit)
    }

    fun assertIsLoading(expected: Boolean = true) = apply {
        assertEquals(expected, vm.uiState.value.isLoading)
    }

    fun assertIsLockedOut(expected: Boolean = true) = apply {
        assertEquals(expected, vm.uiState.value.isLockedOut)
    }

    fun assertFailureCount(expected: Int) = apply {
        assertEquals(expected, vm.uiState.value.failureCount)
    }

    fun assertEmail(expected: String) = apply {
        assertEquals(expected, vm.uiState.value.email)
    }

    fun assertErrorContains(text: String) = apply {
        assertTrue(
            "Expected error containing '$text' but was '${vm.uiState.value.errorMessage}'",
            vm.uiState.value.errorMessage?.contains(text, ignoreCase = true) == true
        )
    }

    fun assertNoError() = apply {
        assertNull(vm.uiState.value.errorMessage)
    }

    fun assertHasError() = apply {
        assertNotNull(vm.uiState.value.errorMessage)
    }

    suspend fun assertNavigateToHomeEvent() {
        vm.events.test(timeout = 5.seconds) {
            vm.onLoginClicked()
            scope.advanceUntilIdle()
            assertTrue(awaitItem() is LoginEvent.NavigateToHome)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
fun TestScope.loginRobot(dispatcher: TestDispatcher): LoginRobot =
    LoginRobot(this, dispatcher)
