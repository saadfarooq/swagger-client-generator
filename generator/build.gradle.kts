plugins {
  kotlin("jvm")
}

kotlin { compilerOptions.freeCompilerArgs.add("-Xcontext-receivers") }

dependencies {
  implementation(project(":typed"))

  implementation(libs.kotlinpoet)
  implementation(libs.swiftpoet)
  implementation(libs.json) // kotlinx.serialization for @SerialName

  // For file operations and YAML processing
  implementation("com.fasterxml.jackson.core:jackson-core:2.16.0")
  implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.16.0")
  implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.16.0")
}

// Custom task for generating API clients from YAML
tasks.register("generateApiClient") {
    group = "generation"
    description = "Generate Kotlin and Swift API clients from OpenAPI YAML"
    
    doFirst {
        println("Generating API clients from YAML specification...")
    }
    
    doLast {
        // Task implementation will call SwaggerClientGenerator class methods
        val generatorClass = "SwaggerClientGeneratorTaskKt"
        javaexec {
            classpath = sourceSets["main"].runtimeClasspath
            mainClass.set(generatorClass)
            workingDir = rootProject.projectDir
            args = project.findProperty("yaml")?.toString()?.let { listOf(it) } ?: emptyList()
        }
    }
}

// Task to update root Package.swift with all generated APIs
tasks.register("updatePackageSwift") {
    group = "generation"
    description = "Update root Package.swift with all generated Swift API packages"
    
    doLast {
        val generatorClass = "UpdatePackageSwiftTaskKt"
        javaexec {
            classpath = sourceSets["main"].runtimeClasspath
            mainClass.set(generatorClass)
            workingDir = rootProject.projectDir
        }
    }
}

// Composite task to generate APIs and update Package.swift
tasks.register("generateAll") {
    group = "generation"
    description = "Generate API clients and update Package.swift"
    dependsOn("updatePackageSwift")
}