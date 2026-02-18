enum LoginTestData {
    static let validEmail = "user@test.com"
    static let validPassword = "password"
    static let invalidEmail = "bad@test.com"
    static let invalidPassword = "wrongpw"
    static let shortPassword = "12345"
    static let minimumPassword = "123456"
    static let untrimmedEmail = "  user@test.com  "
    static let expectedToken = "token-123"
    static let lockoutSeconds = 3
}
