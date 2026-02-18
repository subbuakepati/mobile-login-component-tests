@testable import LoginFeature

final class TestNetworkMonitor: NetworkMonitor {
    var isOnline: Bool

    init(isOnline: Bool = true) {
        self.isOnline = isOnline
    }
}
