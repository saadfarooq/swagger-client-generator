// swift-tools-version: 5.8
import PackageDescription

let package = Package(
    name: "PetStoreAPI",
    platforms: [
        .iOS(.v13),
        .macOS(.v10_15),
        .tvOS(.v13),
        .watchOS(.v6)
    ],
    products: [
        .library(
            name: "PetStoreAPI",
            targets: ["PetStoreAPI"]
        )
    ],
    dependencies: [
        .package(url: "https://github.com/Alamofire/Alamofire.git", from: "5.8.0")
    ],
    targets: [
        .target(
            name: "PetStoreAPI",
            dependencies: ["Alamofire"],
            path: "Sources/PetStoreAPI"
        ),
        .testTarget(
            name: "PetStoreAPITests",
            dependencies: ["PetStoreAPI"],
            path: "Tests/PetStoreAPITests"
        )
    ]
)