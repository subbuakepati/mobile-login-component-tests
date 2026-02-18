package com.example.login.doubles

import com.example.login.AuthRepository

class FakeAuthRepository(
    private val loginResult: suspend (String, String) -> Result<String> = { email, password ->
        if (email == "user@test.com" && password == "password") Result.success("token-123")
        else Result.failure(IllegalArgumentException("Invalid credentials"))
    }
) : AuthRepository {
    private var token: String? = null

    override suspend fun login(email: String, password: String): Result<String> =
        loginResult(email, password)

    override suspend fun persistToken(token: String) { this.token = token }
    override suspend fun readToken(): String? = token
}
