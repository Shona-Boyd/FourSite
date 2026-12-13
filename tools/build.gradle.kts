import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

application {
    mainClass.set("foursite.tools.MainKt")
    applicationName = "puzzle"
}

dependencies {
    implementation(project(":core"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(kotlin("test"))
    testRuntimeOnly(libs.junit.launcher)
}

tasks.test { useJUnitPlatform() }

// Checks puzzles against the content rules. CI runs this on every push.
// By default it checks the sample in this repo. To check the private pack, pass its folder:
//   ./gradlew :tools:checkPuzzles -PpuzzlesDir=../foursite-puzzles/puzzles
tasks.register<JavaExec>("checkPuzzles") {
    group = "verification"
    description = "Checks every authored and built puzzle against the content rules."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("foursite.tools.MainKt")
    val dir = providers.gradleProperty("puzzlesDir").orElse("content/puzzles")
    args("check", rootProject.file(dir.get()).absolutePath)
}

// Run the tool from the repo root, so paths like content/puzzles/... work as written in the docs.
tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}
