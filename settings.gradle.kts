enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
}

include("generator")
include("parser")
include("typed")
//includeBuild("output/ScheduledAlerts/1.1.0/kotlin")