pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DirectStream SDK"

include(":sdk-api", ":sdk", ":sdk-ui", ":sdk-firebase", ":sdk-starter")

// Only source development needs the showcase on the SDK project graph.
if (providers.gradleProperty("showcaseUseLocalSdk").orNull.toBoolean()) {
    include(":showcase")
} else {
    includeBuild("showcase")
}
