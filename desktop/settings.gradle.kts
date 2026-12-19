pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
    }
}

rootProject.name = "FlightTrackerDesktop"

// Shared, UI-free logic (API clients, settings model, map math) used by both apps.
include(":core")
project(":core").projectDir = file("../core")
