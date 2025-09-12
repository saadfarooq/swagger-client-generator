# PetStoreAPI

A simple Pet Store API for testing the generator

## Installation

Add this package to your project using Swift Package Manager:

```swift
dependencies: [
    .package(url: "https://github.com/life360/swagger-client-generator", from: "1.0.0")
]
```

Then add the specific API to your target:

```swift
targets: [
    .target(
        name: "YourTarget",
        dependencies: [
            .product(name: "PetStoreAPI", package: "swagger-client-generator")
        ]
    )
]
```

## Usage

```swift
import PetStoreAPI

// Initialize the API client
let api = PetStoreAPIAPI(baseURL: "https://api.example.com")

// Use async/await for API calls
do {
    let result = try await api.someMethod()
    print(result)
} catch {
    print("API Error: \(error)")
}
```

## Generated from OpenAPI Specification

This package was automatically generated from an OpenAPI/Swagger specification.
- **Version**: 1.0.0
- **Generated**: 2025-09-11T22:17:36.495457

## License

MIT License