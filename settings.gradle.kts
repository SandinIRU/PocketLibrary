pluginManagement {
    repositories {
        // ✅ Google repository (with filters for Android dependencies)
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }

        // ✅ Central repositories for Java/Kotlin libraries
        mavenCentral()

        // ✅ Gradle Plugin Portal (needed for KSP & other Gradle plugins)
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // ✅ Ensures only the repositories listed here are used
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        google()
        mavenCentral()
    }
}

// ✅ Root project name
rootProject.name = "PocketLibrary"

// ✅ Include app module
include(":app")
