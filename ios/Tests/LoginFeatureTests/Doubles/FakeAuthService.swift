import Foundation
@testable import LoginFeature

final class FakeAuthService: AuthService {
    var loginResult: (String, String) -> Result<String, Error> = { email, password in
        if email == "user@test.com", password == "password" {
            return .success("token-123")
        }
        return .failure(NSError(domain: "Auth", code: 401))
    }

    private var token: String?
    private var lockoutExpiry: Date?

    func login(email: String, password: String) async -> Result<String, Error> {
        loginResult(email, password)
    }

    func persistToken(_ token: String) async { self.token = token }
    func readToken() async -> String? { token }

    func saveLockoutExpiry(_ date: Date) async { lockoutExpiry = date }
    func getLockoutExpiry() async -> Date? { lockoutExpiry }
    func clearLockout() async { lockoutExpiry = nil }
}
