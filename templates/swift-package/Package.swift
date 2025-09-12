// swift-tools-version: 5.8
import PackageDescription

let package = Package(
    name: "{{API_NAME}}",
    platforms: [
        .iOS(.v13),
        .macOS(.v10_15),
        .tvOS(.v13),
        .watchOS(.v6)
    ],
    products: [
        .library(
            name: "{{API_NAME}}",
            targets: ["{{API_NAME}}"]
        )
    ],
    dependencies: [
        .package(url: "https://github.com/Alamofire/Alamofire.git", from: "5.8.0")
    ],
    targets: [
        .target(
            name: "{{API_NAME}}",
            dependencies: ["Alamofire"],
            path: "Sources/{{API_NAME}}"
        ),
        .testTarget(
            name: "{{API_NAME}}Tests",
            dependencies: ["{{API_NAME}}"],
            path: "Tests/{{API_NAME}}Tests"
        )
    ]
)