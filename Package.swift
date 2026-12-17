// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "zimbabwe-national-registration-number-with-swift",
    platforms: [.macOS(.v10_15), .iOS(.v13), .tvOS(.v13), .watchOS(.v6)],
    products: [
        .library(name: "PublicProjectsZimbabweNationalRegistrationNumber", targets: ["PublicProjectsZimbabweNationalRegistrationNumber"]),
    ],
    targets: [
        .target(name: "PublicProjectsZimbabweNationalRegistrationNumber", path: "implementations/swift/Sources/PublicProjectsZimbabweNationalRegistrationNumber"),
        .testTarget(name: "PublicProjectsZimbabweNationalRegistrationNumberTests", dependencies: ["PublicProjectsZimbabweNationalRegistrationNumber"], path: "implementations/swift/Tests/PublicProjectsZimbabweNationalRegistrationNumberTests"),
    ]
)
