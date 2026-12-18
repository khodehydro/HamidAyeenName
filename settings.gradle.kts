pluginManagement {
    repositories {
        // Myket mirror first to make Android dependencies more reliable for users in Iran.
        maven("https://maven.myket.ir")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.myket.ir")
        google()
        mavenCentral()
    }
}
rootProject.name = "AyinNameHamid"
include(":app")
