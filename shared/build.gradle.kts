plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktorfit)
    alias(libs.plugins.detekt)
}

detekt {
    buildUponDefaultConfig.set(true)
    source.setFrom("src/commonMain", "src/commonTest", "src/androidMain", "src/androidHostTest")
}

kotlin {
    android {
        namespace = "com.kmm.network_sample"
        compileSdk {
            version = release(libs.versions.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.minSdk.get().toInt()
        withHostTest {}
    }

    // Register the host simulator by default and honor multi-architecture Xcode builds.
    val simulatorArchs = providers.environmentVariable("ARCHS")
        .orElse(providers.systemProperty("os.arch")).get().split(" ")
    val iosTargets = buildList {
        add(iosArm64())
        if ("arm64" in simulatorArchs || "aarch64" in simulatorArchs) add(iosSimulatorArm64())
        if ("x86_64" in simulatorArchs || "amd64" in simulatorArchs) add(iosX64())
    }
    iosTargets.forEach { target ->
        target.binaries.framework {
            baseName = "shared"
        }
        target.binaries.configureEach {
            if (debuggable) {
                // Xcode 27.3 misidentifies Kotlin 2.5.0's prebuilt cache members as AST files.
                // Use a locally built, reusable stdlib cache for both frameworks and tests.
                binaryOption("perFileCacheForStdlib", "false")
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.coroutines.core)
            api(libs.decompose)
            api(libs.koin.core)
            implementation(libs.ktor.core)
            implementation(libs.ktor.content)
            implementation(libs.ktor.json)
            implementation(libs.ktorfit)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.ktor.mock)
            implementation(libs.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.coroutines.android)
            implementation(libs.ktor.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.darwin)
        }
    }
}
