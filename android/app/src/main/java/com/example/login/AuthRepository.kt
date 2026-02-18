package com.example.login

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<String>
    suspend fun persistToken(token: String)
    suspend fun readToken(): String?
}

/** In-memory implementation for dev/testing only — tokens are not persisted across restarts. */
class InMemoryAuthRepository : AuthRepository {
    private var token: String? = null

    override suspend fun login(email: String, password: String): Result<String> =
        if (email == "user@test.com" && password == "password") Result.success("token-123")
        else Result.failure(IllegalArgumentException("Invalid credentials"))

    override suspend fun persistToken(token: String) { this.token = token }
    override suspend fun readToken(): String? = token
}

/**
 * Production implementation using EncryptedSharedPreferences.
 *
 * Usage:
 * ```
 * val repo = SecureAuthRepository(context)
 * ```
 */
class SecureAuthRepository(private val context: android.content.Context) : AuthRepository {

    private val prefs by lazy {
        androidx.security.crypto.EncryptedSharedPreferences.create(
            "secure_auth_prefs",
            androidx.security.crypto.MasterKeys.getOrCreate(
                androidx.security.crypto.MasterKeys.AES256_GCM_SPEC
            ),
            context,
            androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    override suspend fun login(email: String, password: String): Result<String> {
        // TODO: Replace with real network call
        return Result.failure(NotImplementedError("Real network login not implemented"))
    }

    override suspend fun persistToken(token: String) {
        prefs.edit().putString("auth_token", token).apply()
    }

    override suspend fun readToken(): String? = prefs.getString("auth_token", null)
}
