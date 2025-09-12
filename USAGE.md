# Swagger Client Generator - Usage Guide

This document provides comprehensive usage instructions for the Swagger Client Generator system.

## Overview

The Swagger Client Generator automatically creates type-safe API clients for **Kotlin** (JAR) and **Swift** (SPM) from OpenAPI/Swagger YAML specifications, with integrated CI/CD pipeline for automated distribution.

## Architecture

### Components
- **Generator Module**: Core generation logic using OpenAPI parsing
- **Templates**: Pre-configured project templates for Java library and Swift package
- **CI/CD Pipeline**: BuildKite automation for generation, build, and distribution
- **Distribution**: Maven (Kotlin JARs) + Swift Package Manager (unified repo)

### Workflow
```
SwaggerHub → GitHub Push → BuildKite → Generate → Build → Publish → Distribute
```

## Local Development

### Prerequisites
- JDK 11 or later
- Gradle 8.0+
- Git

### Quick Start

1. **Generate from YAML file:**
   ```bash
   ./gradlew :generator:generateApiClient -Pyaml=example-api.yaml
   ```

2. **Update Package.swift for SPM:**
   ```bash
   ./gradlew :generator:updatePackageSwift
   ```

3. **Complete generation workflow:**
   ```bash
   ./gradlew :generator:generateAll
   ```

### Available Tasks

```bash
# Core generation tasks
./gradlew :generator:generateApiClient -Pyaml=path/to/api.yaml  # Generate clients
./gradlew :generator:updatePackageSwift                         # Update SPM manifest
./gradlew :generator:generateAll                                # Generate + update SPM

# Development tasks
./gradlew :generator:compileKotlin                               # Compile generator
./gradlew clean                                                  # Clean all outputs
```

## Output Structure

Generated files are organized by API name and version:

```
output/
└── {ApiName}/           # From OpenAPI info.title
    └── {Version}/       # From OpenAPI info.version
        ├── kotlin/      # Java library project (JAR)
        │   ├── build.gradle.kts
        │   └── src/main/kotlin/
        │       ├── {ApiName}RetrofitApi.kt
        │       └── {Model}*.kt
        └── swift/       # Swift package
            ├── Package.swift
            ├── Sources/{ApiName}/
            │   ├── {ApiName}.swift
            │   └── Models.swift
            └── Tests/{ApiName}Tests/
```

### Example
For `PetStoreAPI` v`1.0.0`:
```
output/PetStoreAPI/1.0.0/
├── kotlin/                          # JAR artifact: petstoreapi-api-1.0.0.jar
└── swift/                           # SPM: import PetStoreAPI
```

## Kotlin Client Usage

### Generated JAR Artifact
- **Group ID**: `com.life360`
- **Artifact ID**: `{api-name-lowercase}-api` (e.g., `petstoreapi-api`)
- **Version**: From OpenAPI spec

### Adding to Android Project
```kotlin
dependencies {
    implementation("com.life360:petstoreapi-api:1.0.0")
}
```

### Usage Example
```kotlin
import com.life360.api.petstoreapi.PetStoreAPIRetrofitApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val retrofit = Retrofit.Builder()
    .baseUrl("https://api.petstore.com/v1/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val api = retrofit.create(PetStoreAPIRetrofitApi::class.java)

// Suspend function usage
val pets = api.getAllPets()
val pet = api.getPet("123")
```

## Swift Client Usage

### Adding to iOS Project
```swift
// Package.swift
dependencies: [
    .package(url: "https://github.com/life360/swagger-client-generator", from: "1.0.0")
]

targets: [
    .target(
        name: "YourApp",
        dependencies: [
            .product(name: "PetStoreAPI", package: "swagger-client-generator")
        ]
    )
]
```

### Usage Example
```swift
import PetStoreAPI

let api = PetStoreAPIAPI(baseURL: "https://api.petstore.com/v1")

// Async/await usage
do {
    let pets = try await api.getAllPets()
    let pet = try await api.getPet(petId: "123")
} catch {
    print("API Error: \(error)")
}
```

## CI/CD Pipeline

### Trigger Conditions
Pipeline triggers on commits that modify `.yaml` or `.yml` files in any directory.

### Pipeline Steps
1. **Generate API Clients** - Processes changed YAML files
2. **Commit Generated Files** - Auto-commits generated code
3. **Create Release Tag** - Tags releases for SPM versioning
4. **Validation** - Builds and validates generated clients

### Environment Variables
Required BuildKite environment variables:
```bash
# Maven publishing
MAVEN_USERNAME=your-maven-username
MAVEN_PASSWORD=your-maven-password

# GitHub Packages
GITHUB_USERNAME=your-github-username  
GITHUB_TOKEN=your-github-token
```

### Manual Pipeline Trigger
```bash
# For testing, trigger with specific YAML
buildkite-agent pipeline upload .buildkite/pipeline.yml
```

## SwaggerHub Integration

### Workflow Setup
1. **SwaggerHub** pushes API changes to `schemas/{api-name}/swagger.yml`
2. **GitHub Webhook** triggers BuildKite on file changes
3. **BuildKite Pipeline** processes changes automatically
4. **Artifacts** are published to Maven and SPM automatically

### Directory Structure
```
schemas/
├── petstore/
│   └── swagger.yml      # PetStore API specification
├── userservice/
│   └── swagger.yml      # UserService API specification  
└── notifications/
    └── swagger.yml      # Notifications API specification
```

## Versioning Strategy

### API Versioning
- **OpenAPI Version**: Extracted from `info.version` in YAML
- **JAR Artifact**: Uses OpenAPI version directly
- **SPM Tags**: Git tags for release tracking

### Git Tagging
```bash
# Automatic tags created by pipeline
generated-20240312-143022    # Timestamp-based
v1.2.0                       # Manual version tags
```

### Consuming Specific Versions
```swift
// SPM - Use specific tag
.package(url: "https://github.com/life360/swagger-client-generator", .exact("v1.2.0"))
```

```kotlin
// Maven - Use specific version
implementation("com.life360:petstoreapi-api:1.2.0")
```

## Troubleshooting

### Common Issues

1. **Template Not Found**
   ```
   ⚠️ Warning: Java library template not found
   ```
   **Solution**: Ensure `templates/` directory exists with proper templates

2. **Compilation Errors**
   ```bash
   ./gradlew :generator:compileKotlin  # Check compilation
   ```

3. **YAML Parsing Errors**
   - Validate YAML syntax
   - Ensure required OpenAPI fields (`info.title`, `info.version`)

4. **Maven Publishing Failures**
   - Check credentials in BuildKite environment
   - Verify repository URLs in template

### Debug Commands
```bash
# Test generation locally
./gradlew :generator:generateApiClient -Pyaml=example-api.yaml

# Check generated structure
tree output/

# Validate Kotlin compilation
cd output/PetStoreAPI/1.0.0/kotlin && ./gradlew build

# Validate Swift package
swift package --package-path . dump-package
```

## Customization

### Template Modification
Templates are in `templates/` directory:
- `templates/java-library/` - Kotlin/Retrofit template
- `templates/swift-package/` - Swift/Alamofire template

### Adding New Generators
1. Implement generator class in `generator/src/main/kotlin/`
2. Add to `SwaggerClientGeneratorTask.kt`
3. Update templates as needed

## Support

### File Structure
- `generator/` - Main generation logic
- `parser/` - OpenAPI YAML parsing
- `typed/` - Type-safe OpenAPI models  
- `templates/` - Project templates
- `.buildkite/` - CI/CD configuration

### Key Files
- `SwaggerClientGeneratorTask.kt` - Main generation orchestrator
- `PackageSwiftGenerator.kt` - SPM manifest updater
- `templates/java-library/build.gradle.kts` - Maven publishing config
- `.buildkite/pipeline.yml` - CI/CD pipeline definition

For issues or questions, refer to the generated documentation or create an issue in the repository.