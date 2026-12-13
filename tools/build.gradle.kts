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
    mainClass.set("wordpuzzle.tools.MainKt")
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

// Validates every authored puzzle in the repo. CI runs this on every push.
tasks.register<JavaExec>("checkPuzzles") {
    group = "verification"
    description = "Checks every authored and built puzzle against the content rules."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("wordpuzzle.tools.MainKt")
    args("check", rootProject.file("content/puzzles").absolutePath)
}

// Run the tool from the repo root, so paths like content/puzzles/... work as written in the docs.
tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}
