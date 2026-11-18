// SPDX-License-Identifier: GPL-3.0-or-later
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.licensee)
}

android {
    namespace = "io.github.fredericgil.glosa"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "io.github.fredericgil.glosa"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // v0.1: signed with the PC's debug key so updates install over each other
            // (docs/v0.1_spec.md §6). A release key, kept outside the repo, replaces it later.
            signingConfig = signingConfigs.getByName("debug")
            vcsInfo.include = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    // F-Droid: no Google-encrypted dependency metadata in the APK.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    androidResources { localeFilters += listOf("en", "es") }
}

// NFR-02: every dependency, transitive ones included, must have a FOSS licence on this list.
// The check runs with `./gradlew check` (task licenseeRelease and friends) and fails the build otherwise.
licensee {
    allow("Apache-2.0")
    allow("MIT")
    allow("BSD-2-Clause")
}

dependencies {
    implementation(project(":core:markdown"))
    implementation(project(":core:anchoring"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.kotlin.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.kotlin.test.junit)
}

// NFR-05: no baseline profiles in the APK. Libraries ship them; F-Droid lists them as a
// reproducibility pitfall (docs/research/technical_2026-11-18.md).
tasks.configureEach {
    if (name.contains("ArtProfile")) enabled = false
}
