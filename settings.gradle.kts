pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    // Release checklist RC-02: R8 pinned to one exact version for a reproducible build. 9.5.32 fixes
    // a race in the 9.5 line; 9.5.33 (2026-11-16) adds two more fixes. The way to pin is R8's README.
    buildscript {
        repositories {
            google()
            mavenCentral()
        }
        dependencies {
            classpath("com.android.tools:r8:9.5.33")
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "glosa"

include(":app")
include(":core:markdown")
include(":core:anchoring")
