pluginManagement {
    repositories {
        google()
        // GitHub-hosted runners can hit Maven Central HTTP 429 for old
        // transitive Android tooling dependencies. Keep Central as the
        // canonical fallback while trying Google's public Central mirror first.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}
rootProject.name = "FoodPlanAI"
include(":app", ":domain")
