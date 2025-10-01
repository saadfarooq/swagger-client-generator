# Playground Module

This module is for testing published API jar dependencies.

## Usage

1. Add your published API jars to the dependencies in `build.gradle.kts`:
   ```kotlin
   dependencies {
       implementation("com.life360:your-api-name:version")
   }
   ```

2. Write test code in `src/main/kotlin/Main.kt`

3. Run the playground:
   ```bash
   ./gradlew :playground:run
   ```

## Example

```kotlin
package com.life360.playground

fun main() {
    // Initialize your API client
    val client = YourApiClient()

    // Test API calls
    val response = client.someEndpoint()
    println(response)
}
```
