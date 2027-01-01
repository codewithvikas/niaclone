pluginManagement {
    includeBuild("build-logic")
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

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "NiaClone"
include(":app")
include(":core:model")
include(":core:common")
include(":core:navigation")
include(":core:analytics")
include(":core:database")
include(":core:datastore-proto")
include(":core:datastore")

check(JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_17)) {
    """
        Now in Android required JDK17+ but this project currently using ${JavaVersion.current()}
        Java Home : [${System.getProperty("java.home")}]
    """.trimIndent()
}
