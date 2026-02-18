import Foundation

public protocol AuthService {
    func login(email: String, password: String) async -> Result<String, Error>
    func persistToken(_ token: String) async
    func readToken() async -> String?
    func saveLockoutExpiry(_ date: Date) async
    func getLockoutExpiry() async -> Date?
    func clearLockout() async
}

#if DEBUG
public final class InMemoryAuthService: AuthService {
    private var token: String? = nil
    private var lockoutExpiry: Date? = nil

    public init() {}

    public func login(email: String, password: String) async -> Result<String, Error> {
        try? await Task.sleep(nanoseconds: 200_000_000) // simulated network delay
        if email == "user@test.com", password == "password" { return .success("token-123") }
        return .failure(NSError(domain: "Auth", code: 401))
    }

    public func persistToken(_ token: String) async { self.token = token }
    public func readToken() async -> String? { token }

    public func saveLockoutExpiry(_ date: Date) async { lockoutExpiry = date }
    public func getLockoutExpiry() async -> Date? { lockoutExpiry }
    public func clearLockout() async { lockoutExpiry = nil }
}
#else
public final class KeychainAuthService: AuthService {
    private let keychain = KeychainManager()

    public init() {}

    public func login(email: String, password: String) async -> Result<String, Error> {
        // TODO: Replace with real network call
        return .failure(NSError(domain: "Auth", code: -1, userInfo: [NSLocalizedDescriptionKey: "Not implemented"]))
    }

    public func persistToken(_ token: String) async {
        keychain.save(key: "auth_token", data: Data(token.utf8))
    }

    public func readToken() async -> String? {
        guard let data = keychain.load(key: "auth_token") else { return nil }
        return String(data: data, encoding: .utf8)
    }

    public func saveLockoutExpiry(_ date: Date) async {
        let data = withUnsafeBytes(of: date.timeIntervalSince1970) { Data($0) }
        keychain.save(key: "lockout_expiry", data: data)
    }

    public func getLockoutExpiry() async -> Date? {
        guard let data = keychain.load(key: "lockout_expiry"),
              data.count == MemoryLayout<TimeInterval>.size else { return nil }
        let interval = data.withUnsafeBytes { $0.load(as: TimeInterval.self) }
        let date = Date(timeIntervalSince1970: interval)
        return date > Date() ? date : nil
    }

    public func clearLockout() async {
        keychain.delete(key: "lockout_expiry")
    }
}
#endif
