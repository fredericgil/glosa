// SPDX-License-Identifier: GPL-3.0-or-later
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    // api: ReviewFile and Comment expose JsonElement for fields other tools add.
    api(libs.kotlinx.serialization.json)
    // The export removes hidden characters (docs/v0.2_spec.md §3.3).
    implementation(project(":core:markdown"))
    testImplementation(libs.kotlin.test.junit)
}

tasks.test {
    // Shared anchor fixtures live in docs/fixtures (docs/v0.1_spec.md §3.2).
    systemProperty("glosa.fixtures", rootProject.file("docs/fixtures").absolutePath)
}
