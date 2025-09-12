// This module contains generated API client files
// No build configuration needed - this is just a container for generated output

plugins {
    base
}

tasks.register("cleanGenerated") {
    description = "Clean all generated API client files"
    doLast {
        delete(fileTree(projectDir) {
            include("**/*.kt")
            include("**/*.swift")
            exclude("build.gradle.kts")
        })
    }
}