plugins {
  alias(libs.plugins.multiplatform)
  alias(libs.plugins.serialization)
    alias(libs.plugins.publish)
//  alias(libs.plugins.dokka)
//    alias(libs.plugins.kover)
}

kotlin {
  explicitApi()
  jvmToolchain(11)

  jvm()
  macosArm64()
  linuxX64()

  sourceSets {
    commonMain {
      dependencies {
        api(libs.json)
        api(libs.kaml)
      }
    }
    jvmTest { dependencies { implementation(libs.test) } }
  }
}

//tasks.withType<DokkaTaskPartial>().configureEach {
//  moduleName.set("OpenAPI Kotlin Parser")
//  dokkaSourceSets {
//    named("commonMain") {
//      includes.from("README.md")
//      sourceLink {
//        localDirectory.set(file("src/commonMain/kotlin"))
//        remoteUrl.set(
//          uri("https://github.com/nomisRev/OpenAPI-kt/tree/main/parser/src/commonMain").toURL()
//        )
//        remoteLineSuffix.set("#L")
//      }
//    }
//  }
//}
