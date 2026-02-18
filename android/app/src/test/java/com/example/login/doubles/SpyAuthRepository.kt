package com.example.login.doubles

import com.example.login.AuthRepository

class SpyAuthRepository(
    private val delayMs: Long = 0,
    private val result: Result<String> = Result.success("token-123")
) : AuthRepository {
    var loginCallCount = 0
        private set

    override suspend fun login(email: String, password: String): Result<String> {
        loginCallCount++
        if (delayMs > 0) kotlinx.coroutines.delay(delayMs)
        return result
    }

    override suspend fun persistToken(token: String) {}
    override suspend fun readToken(): String? = null
}
