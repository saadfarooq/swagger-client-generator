plugins {
  kotlin("jvm")
  application
}

application {
  mainClass.set("MainKt")
}

kotlin { compilerOptions.freeCompilerArgs.add("-Xcontext-receivers") }

dependencies {
  implementation(project(":typed"))

  implementation(libs.kotlinpoet)
  implementation(libs.swiftpoet)
}