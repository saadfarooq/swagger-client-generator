plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.serialization)
    alias(libs.plugins.publish)
//    alias(libs.plugins.dokka)
//    alias(libs.plugins.kover)
}
kotlin {
  jvm()
  //  macosArm64()
  //  linuxX64()

  sourceSets {
    commonMain {
      dependencies {
        api(projects.parser)
        api(libs.ktor.client)
      }
    }
    commonTest { dependencies { implementation(libs.test) } }
  }
}

//tasks.withType<DokkaTaskPartial>().configureEach {
//  moduleName.set("OpenAPI Kotlin Typed")
//  dokkaSourceSets {
//    named("commonMain") {
//      includes.from("README.md")
//      sourceLink {
//        localDirectory.set(file("src/commonMain/kotlin"))
//        remoteUrl.set(
//          uri("https://github.com/nomisRev/OpenAPI-kt/tree/main/typed/src/commonMain").toURL()
//        )
//        remoteLineSuffix.set("#L")
//      }
//    }
//  }
//}
