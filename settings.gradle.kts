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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Interbank"
include(":app")
include(":core:common")
include(":core:ui")
include(":core:designsystem")
include(":core:navigation")
include(":core:testing")
include(":feature:auth")
include(":feature:accounts")
include(":feature:account-detail")