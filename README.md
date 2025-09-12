# Swagger Client Generator

A Kotlin-based code generator that creates type-safe API clients for **Kotlin** and **Swift** from OpenAPI/Swagger YAML specifications.

## Features

- 🚀 **Multi-language support**: Generates both Kotlin (Retrofit) and Swift API clients
- 📁 **Organized output**: Creates structured directories by API name and version
- 🎯 **Type-safe**: Generates strongly-typed data classes and interfaces
- 📖 **Documentation**: Preserves API documentation in generated code
- ⚡ **CLI-based**: Simple command-line interface for integration into build processes

## Quick Start

### Prerequisites

- JDK 11 or later
- Gradle 8.0+

### Building

```bash
./gradlew build
```

### Running

```bash
# Basic usage - generates to default output directory
./gradlew :generator:run --args="path/to/your/swagger.yaml"

# Specify output directory and package
./gradlew :generator:run --args="swagger.yaml --output ./generated --kotlin-package com.mycompany.api"

# Help
./gradlew :generator:run --args="--help"
```

## CLI Usage

```
Usage: SwaggerClientGenerator [OPTIONS] INPUT_YAML

  Generates Kotlin and Swift API clients from OpenAPI/Swagger YAML files

Options:
  -o, --output PATH         Output directory for generated files (default: output)
  --kotlin-package TEXT     Base package name for Kotlin files (default: com.life360.api)
  -h, --help               Show this message and exit

Arguments:
  INPUT_YAML  Path to the OpenAPI/Swagger YAML file
```

## Output Structure

The generator creates an organized directory structure:

```
output/
└── {ApiName}/           # Extracted from OpenAPI info.title
    └── {Version}/       # Extracted from OpenAPI info.version
        ├── kotlin/      # Kotlin/Retrofit client files
        │   ├── ApiRetrofitApi.kt
        │   ├── Model1.kt
        │   └── Model2.kt
        └── swift/       # Swift API client files
            ├── Api.swift
            ├── Models.swift
            └── Requests.swift
```

### Example

For a YAML file with:
```yaml
info:
  title: "Pet Store API"
  version: "1.2.0"
```

Output will be:
```
output/
└── PetStoreAPI/
    └── 1.2.0/
        ├── kotlin/
        └── swift/
```

## Generated Code

### Kotlin (Retrofit)

- **API Interface**: Retrofit-compatible interface with proper HTTP annotations
- **Data Classes**: Kotlin data classes with proper nullability and serialization
- **Type Mapping**: OpenAPI types mapped to appropriate Kotlin types

Example generated Retrofit interface:
```kotlin
internal interface PetStoreRetrofitApi {
    @GET("/pets/{petId}")
    suspend fun getPet(@Path("petId") petId: String): Response<Pet>
    
    @POST("/pets")
    suspend fun createPet(@Body request: CreatePetRequest): Response<Pet>
}
```

### Swift

- **API Methods**: Swift async/await methods with proper error handling
- **Models**: Swift structs with Codable conformance
- **Type Safety**: Strong typing with optionals for nullable fields

## Configuration

### Kotlin Package Structure

The generator creates packages in the format:
```
{base-package}.{api-name-lowercase}
```

For example, with `--kotlin-package com.company.api` and API name "PetStore":
```kotlin
package com.company.api.petstore
```

## Integration Examples

### Gradle Build Script

```kotlin
tasks.register<Exec>("generateApiClient") {
    group = "api"
    description = "Generate API client from OpenAPI spec"
    
    workingDir = rootDir
    commandLine = listOf(
        "./gradlew", ":generator:run", "--args",
        "specs/api.yaml --output generated --kotlin-package com.myapp.api"
    )
}
```

### CI/CD Pipeline

```yaml
# .github/workflows/generate-api.yml
- name: Generate API Clients
  run: |
    ./gradlew :generator:run --args="api-spec.yaml --output ./generated"
    
- name: Commit generated files
  run: |
    git add generated/
    git commit -m "Update generated API clients"
```

## Type Mappings

### OpenAPI → Kotlin

| OpenAPI Type | Kotlin Type |
|--------------|-------------|
| `string` | `String` |
| `integer` | `Int` |
| `number` | `Double` |
| `boolean` | `Boolean` |
| `array` | `List<T>` |
| `object` | Custom data class |

### OpenAPI → Swift

| OpenAPI Type | Swift Type |
|--------------|------------|
| `string` | `String` |
| `integer` | `Int` |
| `number` | `Double` |
| `boolean` | `Bool` |
| `array` | `[T]` |
| `object` | Custom struct |

## Development

### Project Structure

- `generator/` - Main CLI application and code generators
- `parser/` - OpenAPI YAML parsing (multiplatform)
- `typed/` - Type-safe OpenAPI model definitions
- `output/` - Generated output files (gitignored by default)

### Adding New Generators

1. Create a new generator class implementing the generation logic
2. Add type mappings for your target language
3. Integrate with the CLI in `SwaggerClientGenerator.kt`

### Running Tests

```bash
./gradlew test
```

## Limitations

- Currently supports OpenAPI 3.0+ specifications
- JSON request/response bodies only (no XML, form-data, etc.)
- Basic authentication and parameter types
- No support for OpenAPI extensions

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

[Add your license here]

## Changelog

### v2.0.0
- ✨ CLI-based interface with argument parsing
- 📁 Organized output structure by API name and version
- 🔧 Improved OpenAPI parsing and type extraction
- 📚 Comprehensive documentation

### v1.0.0
- Initial version with basic Kotlin and Swift generation