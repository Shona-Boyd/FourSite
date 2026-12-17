plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "foursite.app"
    // The 2026.12 Compose libraries need Android 37.1 to build against. targetSdk stays 36.
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "io.github.shonaboyd.foursite"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.3.0"
    }

    // The release build is signed with the owner's upload key, read from four environment values
    // that a GitHub Actions run fills from repository secrets. No key or password lives in the
    // repo. Without them, a release build is made unsigned, so every other build works as before.
    // The steps to make the key and add the secrets are in docs/release/signing.md.
    val keystoreFile = providers.environmentVariable("FOURSITE_KEYSTORE_FILE").orNull
    val keystorePassword = providers.environmentVariable("FOURSITE_KEYSTORE_PASSWORD").orNull
    val uploadKeyAlias = providers.environmentVariable("FOURSITE_KEY_ALIAS").orNull
    val uploadKeyPassword = providers.environmentVariable("FOURSITE_KEY_PASSWORD").orNull
    val canSign = listOf(keystoreFile, keystorePassword, uploadKeyAlias, uploadKeyPassword).all { !it.isNullOrBlank() }

    signingConfigs {
        if (canSign) {
            create("upload") {
                storeFile = file(keystoreFile!!)
                storePassword = keystorePassword
                keyAlias = uploadKeyAlias
                keyPassword = uploadKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (canSign) {
                signingConfig = signingConfigs.getByName("upload")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    // The screen tests run on the build machine under Robolectric, which needs the app's resources.
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    // Accessibility problems that lint can find stop the build instead of warning.
    lint {
        error += setOf("ContentDescription", "ClickableViewAccessibility", "KeyboardInaccessibleWidget", "LabelFor")
    }
}

// Kotlin is built into the Android plugin from 9.0, and its JVM target follows compileOptions.

/**
 * Copies the built puzzles into the app's assets, so the app plays offline and reads exactly the
 * files the puzzle tool checked. Pass -PpuzzlesDir to bundle the private pack instead of the sample.
 */
abstract class CopyPuzzles : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val builtDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val target = outputDir.get().asFile.resolve("puzzles")
        target.deleteRecursively()
        target.mkdirs()
        val files = builtDir.get().asFile.listFiles { file -> file.extension == "json" }.orEmpty()
        check(files.isNotEmpty()) { "No built puzzles in ${builtDir.get().asFile}" }
        files.sortedBy { it.name }.forEach { it.copyTo(target.resolve(it.name)) }
    }
}

val puzzlesDir = providers.gradleProperty("puzzlesDir").orElse("content/puzzles")

val copyPuzzles = tasks.register<CopyPuzzles>("copyPuzzles") {
    builtDir.set(rootProject.layout.projectDirectory.dir(puzzlesDir.map { "$it/built" }))
    outputDir.set(layout.buildDirectory.dir("generated/puzzles"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyPuzzles, CopyPuzzles::outputDir)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)
    testImplementation(libs.junit4)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.junit4.accessibility)
    testImplementation(libs.robolectric)
}

// Show the whole failure in the build log, so a failed test can be read without the report.
tasks.withType<Test>().configureEach {
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = false
    }
}
