import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "foursite.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.shonaboyd.foursite"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.2.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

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
}
