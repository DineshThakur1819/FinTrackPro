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

rootProject.name = "Fintrackpro"
// ── Application ────────────────────────────────────────────────────────────
include(":app")
include(":build-logic")
include(":build-logic:convention")

// ── Core modules ───────────────────────────────────────────────────────────
include(":core")
include(":core:analytics")
include(":core:featureflags")
include(":core:auth")
include(":core:common")
include(":core:data")
include(":core:database")
include(":core:domain")
include(":core:graphql")
include(":core:network")
include(":core:security")
include(":core:testing")
include(":core:ui")
// ── Feature modules ────────────────────────────────────────────────────────
include(":feature")
include(":feature:analytics")
include(":feature:auth")
include(":feature:budget")
include(":feature:dashboard")
include(":feature:dsa")
include(":feature:openbanking")
include(":feature:security")
include(":feature:settings")
include(":feature:sync")
include(":feature:transactions")
