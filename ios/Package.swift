// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "LoginFeature",
    platforms: [
        .iOS(.v15),
        .macOS(.v12) // optional, but helps SwiftPM on Mac
    ],
    products: [
        .library(name: "LoginFeature", targets: ["LoginFeature"])
    ],
    targets: [
        .target(
            name: "LoginFeature",
            dependencies: []
        ),
        .testTarget(
            name: "LoginFeatureTests",
            dependencies: ["LoginFeature"]
        )
    ]
)
