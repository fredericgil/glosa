// SPDX-License-Identifier: GPL-3.0-or-later

// Release checklist RC-04 (2): the build-tool libraries of the bundle build-tool-fixes, at the
// smallest version that fixes each one's advisory. They run only while the APK is built, never on
// the phone (decisions.md 2026-11-22 — Build-tool libraries with known vulnerabilities accepted for
// v0.2.0 (RC-04 (2))). Lint's classpath gets the same constraints in app/build.gradle.kts.
buildscript {
    dependencies {
        constraints {
            libs.bundles.build.tool.fixes.get().forEach { classpath("${it.module}:${it.version}") }
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.licensee) apply false
}
