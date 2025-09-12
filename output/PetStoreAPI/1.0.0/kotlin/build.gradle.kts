plugins {
    kotlin("jvm") version "1.9.20"
    `maven-publish`
    `java-library`
}

// These values will be replaced by the generator
val apiName = "PetStoreAPI"
val apiVersion = "1.0.0"
val apiDescription = "A simple Pet Store API for testing the generator"
val apiPackageName = "com.life360.api.petstoreapi"

group = "com.life360"
version = apiVersion
description = apiDescription

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(11))
    }
}

kotlin {
    jvmToolchain(11)
}

repositories {
    mavenCentral()
}

dependencies {
    // Retrofit and serialization dependencies
    api("com.squareup.retrofit2:retrofit:2.9.0")
    api("com.squareup.retrofit2:converter-gson:2.9.0")
    api("com.google.code.gson:gson:2.10.1")
    
    // Coroutines for suspend functions
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    
    // Optional: OkHttp for HTTP client
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            
            groupId = "com.life360"
            artifactId = apiName.lowercase().replace(" ", "-") + "-api"
            version = apiVersion
            
            pom {
                name.set("$apiName API Client")
                description.set(apiDescription)
                url.set("https://github.com/life360/swagger-client-generator")
                
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                
                developers {
                    developer {
                        id.set("life360")
                        name.set("Life360 Engineering")
                        email.set("engineering@life360.com")
                    }
                }
                
                scm {
                    connection.set("scm:git:git://github.com/life360/swagger-client-generator.git")
                    developerConnection.set("scm:git:ssh://github.com:life360/swagger-client-generator.git")
                    url.set("https://github.com/life360/swagger-client-generator")
                }
            }
        }
    }
    
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/life360/swagger-client-generator")
            credentials {
                username = project.findProperty("gpr.user") as String? ?: System.getenv("USERNAME")
                password = project.findProperty("gpr.key") as String? ?: System.getenv("TOKEN")
            }
        }
        
        // Add other repositories as needed (e.g., internal Nexus)
        val internalUrl = project.findProperty("maven.internal.url") as String? ?: System.getenv("MAVEN_INTERNAL_URL")
        if (internalUrl != null && internalUrl.isNotEmpty()) {
            maven {
                name = "Life360Internal"
                url = uri(internalUrl)
                credentials {
                    username = project.findProperty("maven.internal.username") as String? ?: System.getenv("MAVEN_USERNAME")
                    password = project.findProperty("maven.internal.password") as String? ?: System.getenv("MAVEN_PASSWORD")
                }
            }
        }
    }
}