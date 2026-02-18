import XCTest
@testable import LoginFeature

@MainActor
final class LoginRobot {
    private var auth: AuthService = FakeAuthService()
    private var network: NetworkMonitor = TestNetworkMonitor(isOnline: true)
    private var lockoutSeconds: Int = 30
    private var sleepFn: ((UInt64) async -> Void)?

    private var vm: LoginViewModel!

    @discardableResult
    func withAuth(_ auth: AuthService) -> LoginRobot {
        self.auth = auth
        return self
    }

    @discardableResult
    func withNetwork(online: Bool) -> LoginRobot {
        self.network = TestNetworkMonitor(isOnline: online)
        return self
    }

    @discardableResult
    func withLockoutSeconds(_ seconds: Int) -> LoginRobot {
        self.lockoutSeconds = seconds
        return self
    }

    @discardableResult
    func withSleep(_ sleep: @escaping (UInt64) async -> Void) -> LoginRobot {
        self.sleepFn = sleep
        return self
    }

    @discardableResult
    func build() -> LoginRobot {
        if let sleepFn = sleepFn {
            vm = LoginViewModel(auth: auth, network: network, lockoutSeconds: lockoutSeconds, sleep: sleepFn)
        } else {
            vm = LoginViewModel(auth: auth, network: network, lockoutSeconds: lockoutSeconds)
        }
        return self
    }

    // --- Actions ---

    @discardableResult
    func enterEmail(_ email: String) -> LoginRobot {
        vm.setEmail(email)
        return self
    }

    @discardableResult
    func enterPassword(_ password: String) -> LoginRobot {
        vm.setPassword(password)
        return self
    }

    @discardableResult
    func toggleRememberMe(_ enabled: Bool) -> LoginRobot {
        vm.setRememberMe(enabled)
        return self
    }

    @discardableResult
    func tapLogin() async -> LoginRobot {
        await vm.login()
        return self
    }

    @discardableResult
    func enterValidCredentials() -> LoginRobot {
        enterEmail(LoginTestData.validEmail)
        enterPassword(LoginTestData.validPassword)
        return self
    }

    @discardableResult
    func enterInvalidCredentials() -> LoginRobot {
        enterEmail(LoginTestData.invalidEmail)
        enterPassword(LoginTestData.invalidPassword)
        return self
    }

    @discardableResult
    func failLoginTimes(_ times: Int) async -> LoginRobot {
        for _ in 0..<times {
            await vm.login()
        }
        return self
    }

    // --- Assertions ---

    @discardableResult
    func assertCanSubmit(_ expected: Bool = true, file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertEqual(vm.state.canSubmit, expected, file: file, line: line)
        return self
    }

    @discardableResult
    func assertIsLoading(_ expected: Bool = true, file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertEqual(vm.state.isLoading, expected, file: file, line: line)
        return self
    }

    @discardableResult
    func assertIsLockedOut(_ expected: Bool = true, file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertEqual(vm.state.isLockedOut, expected, file: file, line: line)
        return self
    }

    @discardableResult
    func assertFailureCount(_ expected: Int, file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertEqual(vm.state.failureCount, expected, file: file, line: line)
        return self
    }

    @discardableResult
    func assertEmail(_ expected: String, file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertEqual(vm.state.email, expected, file: file, line: line)
        return self
    }

    @discardableResult
    func assertErrorContains(_ text: String, file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertTrue(
            vm.state.errorMessage?.lowercased().contains(text.lowercased()) == true,
            "Expected error containing '\(text)' but was '\(vm.state.errorMessage ?? "nil")'",
            file: file, line: line
        )
        return self
    }

    @discardableResult
    func assertNoError(file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertNil(vm.state.errorMessage, file: file, line: line)
        return self
    }

    @discardableResult
    func assertHasError(file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertNotNil(vm.state.errorMessage, file: file, line: line)
        return self
    }

    @discardableResult
    func assertNavigateHomeEvent(file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertEqual(vm.event, .navigateHome, file: file, line: line)
        return self
    }

    @discardableResult
    func assertServiceNotCalled(_ spy: SpyAuthService, file: StaticString = #filePath, line: UInt = #line) -> LoginRobot {
        XCTAssertFalse(spy.called, file: file, line: line)
        return self
    }

    func readToken() async -> String? {
        await auth.readToken()
    }
}
