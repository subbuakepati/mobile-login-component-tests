import Foundation

@MainActor
public final class LoginViewModel: ObservableObject {

    public enum Event: Equatable { case navigateHome }

    @Published public private(set) var state = LoginState()
    @Published public var event: Event? = nil

    private let auth: AuthService
    private let network: NetworkMonitor
    private let lockoutSeconds: Int
    private let sleep: (UInt64) async -> Void // nanoseconds
    private var lockoutTask: Task<Void, Never>?

    public init(
        auth: AuthService,
        network: NetworkMonitor,
        lockoutSeconds: Int = 30,
        sleep: @escaping (UInt64) async -> Void = { ns in try? await Task.sleep(nanoseconds: ns) }
    ) {
        self.auth = auth
        self.network = network
        self.lockoutSeconds = lockoutSeconds
        self.sleep = sleep

        state.isOffline = !network.isOnline
        if state.isOffline { state.errorMessage = "You are offline. Please check your connection." }
    }

    deinit {
        lockoutTask?.cancel()
    }

    public func checkPersistedLockout() async {
        if let expiry = await auth.getLockoutExpiry() {
            let remaining = Int(expiry.timeIntervalSinceNow)
            if remaining > 0 {
                await startLockout(seconds: remaining)
            } else {
                await auth.clearLockout()
            }
        }
    }

    public func setEmail(_ v: String) {
        state.email = v.trimmingCharacters(in: .whitespacesAndNewlines)
        state.errorMessage = nil
    }

    public func setPassword(_ v: String) { state.password = v; state.errorMessage = nil }
    public func setRememberMe(_ v: Bool) { state.rememberMe = v }

    public func loginTapped() {
        guard state.canSubmit else { return }
        Task { await login() }
    }

    public func login() async {
        if !network.isOnline {
            state.isOffline = true
            state.errorMessage = "You are offline. Please check your connection."
            return
        }

        state.isOffline = false
        state.isLoading = true
        state.errorMessage = nil

        let result = await auth.login(email: state.email, password: state.password)

        switch result {
        case .success(let token):
            if state.rememberMe { await auth.persistToken(token) }
            state.isLoading = false
            state.failureCount = 0
            event = .navigateHome

        case .failure:
            state.isLoading = false
            state.failureCount += 1
            state.errorMessage = "Login failed. Please try again."
            if state.failureCount >= 3 {
                await auth.saveLockoutExpiry(Date().addingTimeInterval(TimeInterval(lockoutSeconds)))
                await startLockout()
            }
        }
    }

    private func startLockout(seconds: Int? = nil) async {
        let duration = seconds ?? lockoutSeconds
        state.isLockedOut = true
        state.lockoutSecondsRemaining = duration

        lockoutTask?.cancel()
        lockoutTask = Task { [sleep] in
            for sec in stride(from: duration, to: 0, by: -1) {
                guard !Task.isCancelled else { return }
                await sleep(1_000_000_000)
                guard !Task.isCancelled else { return }
                await MainActor.run { [weak self] in
                    self?.state.lockoutSecondsRemaining = sec - 1
                }
            }
        }
        await lockoutTask?.value

        if lockoutTask?.isCancelled == false {
            state.isLockedOut = false
            state.lockoutSecondsRemaining = 0
            state.failureCount = 0
            await auth.clearLockout()
        }
    }
}
