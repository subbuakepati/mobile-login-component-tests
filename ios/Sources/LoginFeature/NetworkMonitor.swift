import Foundation

public protocol NetworkMonitor {
    var isOnline: Bool { get }
}

public final class FakeNetworkMonitor: NetworkMonitor {
    public var isOnline: Bool
    public init(isOnline: Bool) { self.isOnline = isOnline }
}
