package com.example.login

import com.example.login.doubles.FakeAuthRepository
import com.example.login.doubles.SpyAuthRepository
import com.example.login.fixtures.LoginTestData
import com.example.login.robot.loginRobot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @get:Rule
    val mainRule = MainDispatcherRule(dispatcher)

    @Test
    fun `validation enables and disables submit button`() = runTest(dispatcher) {
        loginRobot(dispatcher)
            .build()
            .assertCanSubmit(false)
            .enterEmail(LoginTestData.UNTRIMMED_EMAIL)
            .enterPassword(LoginTestData.VALID_PASSWORD)
            .assertCanSubmit(true)
    }

    @Test
    fun `successful login triggers navigation event`() = runTest(dispatcher) {
        val robot = loginRobot(dispatcher)
            .build()
            .enterValidCredentials()

        robot.assertNavigateToHomeEvent()
    }

    @Test
    fun `failed login increments failure count`() = runTest(dispatcher) {
        loginRobot(dispatcher)
            .build()
            .enterInvalidCredentials()
            .tapLogin()
            .advanceUntilIdle()
            .assertFailureCount(1)
    }

    @Test
    fun `lockout activates after 3 failures and resets`() = runTest(dispatcher) {
        loginRobot(dispatcher)
            .withLockoutSeconds(LoginTestData.LOCKOUT_SECONDS)
            .build()
            .enterInvalidCredentials()
            .failLoginTimes(3)
            .advanceTimeBy(1)
            .assertIsLockedOut(true)
            .advanceTimeBy(5_000)
            .advanceUntilIdle()
            .assertIsLockedOut(false)
            .assertFailureCount(0)
    }

    @Test
    fun `offline state shows error and prevents service call`() = runTest(dispatcher) {
        val spy = SpyAuthRepository()

        loginRobot(dispatcher)
            .withAuth(spy)
            .withNetwork(false)
            .build()
            .advanceUntilIdle()
            .enterValidCredentials()
            .tapLogin()
            .advanceUntilIdle()
            .assertErrorContains("Offline")

        assertEquals(0, spy.loginCallCount)
    }

    @Test
    fun `remember me enabled persists token on success`() = runTest(dispatcher) {
        val repo = FakeAuthRepository()

        loginRobot(dispatcher)
            .withAuth(repo)
            .build()
            .enterValidCredentials()
            .toggleRememberMe(true)
            .tapLogin()
            .advanceUntilIdle()

        assertEquals(LoginTestData.EXPECTED_TOKEN, repo.readToken())
    }

    @Test
    fun `email input is trimmed`() = runTest(dispatcher) {
        loginRobot(dispatcher)
            .build()
            .enterEmail(LoginTestData.UNTRIMMED_EMAIL)
            .assertEmail(LoginTestData.VALID_EMAIL)
    }

    @Test
    fun `rapid login clicks do not trigger multiple requests`() = runTest(dispatcher) {
        val spy = SpyAuthRepository(delayMs = 1_000)

        loginRobot(dispatcher)
            .withAuth(spy)
            .build()
            .enterValidCredentials()
            .tapLogin()
            .advanceTimeBy(1)
            .assertIsLoading(true)
            .tapLogin()
            .advanceUntilIdle()

        assertEquals(1, spy.loginCallCount)
    }

    @Test
    fun `error message is cleared on input change`() = runTest(dispatcher) {
        loginRobot(dispatcher)
            .build()
            .enterInvalidCredentials()
            .tapLogin()
            .advanceUntilIdle()
            .assertHasError()
            .enterEmail("other@test.com")
            .assertNoError()
    }

    @Test
    fun `lockout prevents login click`() = runTest(dispatcher) {
        loginRobot(dispatcher)
            .withLockoutSeconds(LoginTestData.LONG_LOCKOUT_SECONDS)
            .build()
            .enterInvalidCredentials()
            .failLoginTimes(3)
            .advanceTimeBy(1)
            .assertIsLockedOut(true)
            .assertCanSubmit(false)
    }

    @Test
    fun `password shorter than 6 chars disables submit`() = runTest(dispatcher) {
        loginRobot(dispatcher)
            .build()
            .enterEmail(LoginTestData.VALID_EMAIL)
            .enterPassword(LoginTestData.SHORT_PASSWORD)
            .assertCanSubmit(false)
            .enterPassword(LoginTestData.MINIMUM_PASSWORD)
            .assertCanSubmit(true)
    }

    @Test
    fun `remember me disabled does not persist token`() = runTest(dispatcher) {
        val repo = FakeAuthRepository()

        loginRobot(dispatcher)
            .withAuth(repo)
            .build()
            .enterValidCredentials()
            .toggleRememberMe(false)
            .tapLogin()
            .advanceUntilIdle()

        assertNull(repo.readToken())
    }
}
