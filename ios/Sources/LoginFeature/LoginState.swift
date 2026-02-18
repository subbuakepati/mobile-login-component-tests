import Foundation

public struct LoginState: Equatable {
    public var email: String = ""
    public var password: String = ""
    public var rememberMe: Bool = false

    public var isLoading: Bool = false
    public var failureCount: Int = 0

    public var isLockedOut: Bool = false
    public var lockoutSecondsRemaining: Int = 0

    public var isOffline: Bool = false
    public var errorMessage: String? = nil

    public init() {}

    public var isEmailValid: Bool {
        let pattern = "[A-Z0-9a-z._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"
        return NSPredicate(format: "SELF MATCHES %@", pattern).evaluate(with: email)
    }
    public var isPasswordValid: Bool { password.count >= 6 }
    public var canSubmit: Bool { !isLoading && !isOffline && !isLockedOut && isEmailValid && isPasswordValid }
}
