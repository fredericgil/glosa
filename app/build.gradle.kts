// SPDX-License-Identifier: GPL-3.0-or-later
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.licensee)
}

android {
    namespace = "io.github.fredericgil.glosa"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "io.github.fredericgil.glosa"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        // NFR-34
        versionCode = 3
        versionName = "0.3.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            // Release checklist RC-02: no resource shrinker (F-Droid discourages it for reproducible builds).
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // RC-01: no signing settings. The build gives the same unsigned APK here and on F-Droid's
            // servers; the PO signs it with scripts/sign_release.sh and the release key.
            vcsInfo.include = false
        }
        // Release candidate (decisions.md 2026-12-02 — v0.3 release candidate: "Glosa RC" beside the
        // published app): built like the release, with its own applicationId and name (src/rc) so it
        // installs beside the published Glosa, and signed with the debug key, never the release key.
        create("rc") {
            initWith(getByName("release"))
            applicationIdSuffix = ".rc"
            signingConfig = signingConfigs.getByName("debug")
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
    // FR-37: the dependency report goes into the APK's assets for the third-party list.
    bundleAndroidAsset.set(true)
}

/** FR-36: the GPL text in the APK comes from the repository's LICENSE, so there is one copy to keep. */
abstract class LicenceAssetTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val licence: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val dir = outputDir.get().asFile.resolve("licences").apply { mkdirs() }
        licence.get().asFile.copyTo(dir.resolve("GPL-3.0.txt"), overwrite = true)
    }
}

val licenceAsset = tasks.register<LicenceAssetTask>("licenceAsset") {
    licence.set(rootProject.layout.projectDirectory.file("LICENSE"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(licenceAsset, LicenceAssetTask::outputDir)
    }
}

// FR-37: ThirdPartyTest reads the release dependency report.
tasks.withType<Test>().configureEach {
    dependsOn("licenseeAndroidRelease")
    systemProperty("glosa.licenseeReport", layout.buildDirectory.file("reports/licensee/androidRelease/artifacts.json").get().asFile.absolutePath)
    systemProperty("glosa.licenceAssets", layout.projectDirectory.dir("src/main/assets/licences").asFile.absolutePath)
}

dependencies {
    // Release checklist RC-04 (2): lint's own classpath, with the same fixed build-tool libraries as
    // the build classpath (root build.gradle.kts).
    constraints {
        libs.bundles.build.tool.fixes.get().forEach { add("androidLintTool", "${it.module}:${it.version}") }
    }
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
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.kotlin.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.kotlin.test.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}

// NFR-05: no baseline profiles in the APK. Libraries ship them; F-Droid lists them as a
// reproducibility pitfall (docs/research/technical_2026-11-18.md).
tasks.configureEach {
    if (name.contains("ArtProfile")) enabled = false
}
