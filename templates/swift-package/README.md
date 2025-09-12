# {{API_NAME}}

{{API_DESCRIPTION}}

## Installation

Add this package to your project using Swift Package Manager:

```swift
dependencies: [
    .package(url: "https://github.com/life360/swagger-client-generator", from: "{{API_VERSION}}")
]
```

Then add the specific API to your target:

```swift
targets: [
    .target(
        name: "YourTarget",
        dependencies: [
            .product(name: "{{API_NAME}}", package: "swagger-client-generator")
        ]
    )
]
```

## Usage

```swift
import {{API_NAME}}

// Initialize the API client
let api = {{API_NAME}}API(baseURL: "{{BASE_URL}}")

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
- **Version**: {{API_VERSION}}
- **Generated**: {{GENERATION_DATE}}

## License

MIT License