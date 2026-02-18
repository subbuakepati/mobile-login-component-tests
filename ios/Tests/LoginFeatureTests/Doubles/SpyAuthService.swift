import Foundation
@testable import LoginFeature

final class SpyAuthService: AuthService {
    var called = false
    var loginCallCount = 0

    func login(email: String, password: String) async -> Result<String, Error> {
        called = true
        loginCallCount += 1
        return .success("x")
    }

    func persistToken(_ token: String) async {}
    func readToken() async -> String? { nil }
    func saveLockoutExpiry(_ date: Date) async {}
    func getLockoutExpiry() async -> Date? { nil }
    func clearLockout() async {}
}
