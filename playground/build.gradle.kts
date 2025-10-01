plugins {
    kotlin("jvm")
    application
}

repositories {
    mavenCentral()
    google()
    mavenLocal()
}

dependencies {
    // Published API jars from local maven
    implementation("com.life360:scheduledalerts-api:1.1.0")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
}

application {
    mainClass.set("com.life360.playground.MainKt")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
