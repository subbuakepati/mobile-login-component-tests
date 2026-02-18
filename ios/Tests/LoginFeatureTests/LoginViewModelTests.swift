import XCTest
@testable import LoginFeature

@MainActor
final class LoginViewModelTests: XCTestCase {

    func testValidationEnablesDisablesButton() {
        LoginRobot()
            .build()
            .assertCanSubmit(false)
            .enterEmail(LoginTestData.validEmail)
            .enterPassword(LoginTestData.validPassword)
            .assertCanSubmit(true)
    }

    func testSuccessNavigationEvent() async {
        await LoginRobot()
            .build()
            .enterValidCredentials()
            .tapLogin()
            .assertNavigateHomeEvent()
    }

    func testErrorIncrementsFailureCount() async {
        await LoginRobot()
            .build()
            .enterInvalidCredentials()
            .tapLogin()
            .assertFailureCount(1)
    }

    func testLockoutAfter3Failures() async {
        var sleepCalls = 0

        let robot = LoginRobot()
            .withLockoutSeconds(LoginTestData.lockoutSeconds)
            .withSleep { _ in sleepCalls += 1 }
            .build()
            .enterInvalidCredentials()

        await robot.failLoginTimes(3)

        robot
            .assertIsLockedOut(false)
            .assertFailureCount(0)

        XCTAssertGreaterThanOrEqual(sleepCalls, 3)
    }

    func testOfflineShowsMessageAndNoServiceCall() async {
        let spy = SpyAuthService()

        await LoginRobot()
            .withAuth(spy)
            .withNetwork(online: false)
            .build()
            .enterValidCredentials()
            .tapLogin()
            .assertServiceNotCalled(spy)
            .assertErrorContains("offline")
    }

    func testRememberMePersistsToken() async {
        let robot = LoginRobot()
            .build()
            .enterValidCredentials()
            .toggleRememberMe(true)

        await robot.tapLogin()

        let token = await robot.readToken()
        XCTAssertEqual(token, LoginTestData.expectedToken)
    }
}
