import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun signingValue(key: String, env: String): String? =
    keystoreProps.getProperty(key) ?: System.getenv(env)

val releaseStoreFile = signingValue("storeFile", "AETHER_KEYSTORE_FILE")
val hasReleaseSigning = releaseStoreFile != null && file(releaseStoreFile).exists()

android {
    namespace = "com.aether.client"
    compileSdk = 35
    ndkVersion = "27.0.12077973"

    defaultConfig {
        applicationId = "com.aether.client"
        minSdk = 30
        targetSdk = 35
        versionCode = (project.findProperty("rustclient.versionCode") as String?)?.toInt() ?: 10
        versionName = (project.findProperty("rustclient.versionName") as String?) ?: "1.2.0"
        resourceConfigurations += listOf("en", "tr")
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
        buildConfigField("String", "CORE_EXPECTED", "\"1.1.0\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = signingValue("storePassword", "AETHER_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "AETHER_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "AETHER_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                // Unsigned on purpose: a release build must never ship with the
                // debug key. CI fails the release job when signing is missing.
                null
            }
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
            "-opt-in=kotlinx.serialization.ExperimentalSerializationApi",
        )
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
        resources {
            excludes += setOf(
                "META-INF/{AL2.0,LGPL2.1}",
                "META-INF/DEPENDENCIES",
                "META-INF/*.kotlin_module",
            )
        }
    }

    testOptions {
        unitTests.all {
            it.useJUnit()
            it.workingDir = projectDir
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = true
        warningsAsErrors = false
        disable += setOf("GradleDependency", "NewerVersionAvailable", "UnusedResources")
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    testImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}

// ---------------------------------------------------------------------------
// Rust cross-compilation
// ---------------------------------------------------------------------------
val skipRust = project.hasProperty("aether.skipRust")

val cargoBuild = tasks.register<Exec>("cargoBuildRust") {
    group = "rust"
        description = "Cross-compiles the RUST CLIENT Rust core into app/src/main/jniLibs/arm64-v8a."
    workingDir = rootProject.projectDir.parentFile
    commandLine("bash", "scripts/build-rust.sh")
}

tasks.matching { it.name == "preBuild" }.configureEach {
    if (!skipRust) dependsOn(cargoBuild)
}

// Host build of the JNI library so JVM unit tests exercise the real native core.
val hostRustDir = rootProject.projectDir.parentFile.resolve("rust")
val cargoBuildHost = tasks.register<Exec>("cargoBuildHost") {
    group = "rust"
    description = "Builds libaether for the build host (JVM unit tests)."
    workingDir = hostRustDir
    // No declared outputs: cargo itself is incremental, and this guarantees the
    // tests never run against a library older than the Rust sources.
    commandLine("cargo", "build", "--release", "-p", "aether-jni")
}

tasks.withType<Test>().configureEach {
    if (!project.hasProperty("aether.skipHostRust")) {
        dependsOn(cargoBuildHost)
    }
    systemProperty("java.library.path", hostRustDir.resolve("target/release").absolutePath)
    systemProperty("aether.native.dir", hostRustDir.resolve("target/release").absolutePath)
}
