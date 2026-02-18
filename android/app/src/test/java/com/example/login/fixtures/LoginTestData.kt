package com.example.login.fixtures

object LoginTestData {
    const val VALID_EMAIL = "user@test.com"
    const val VALID_PASSWORD = "password"
    const val INVALID_EMAIL = "bad@test.com"
    const val INVALID_PASSWORD = "wrongpw"
    const val SHORT_PASSWORD = "12345"
    const val MINIMUM_PASSWORD = "123456"
    const val UNTRIMMED_EMAIL = "  user@test.com  "
    const val EXPECTED_TOKEN = "token-123"
    const val LOCKOUT_SECONDS = 5
    const val LONG_LOCKOUT_SECONDS = 60
}
