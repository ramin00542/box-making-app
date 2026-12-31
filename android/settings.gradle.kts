pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android(\\..*)?")
                includeGroupByRegex("com\\.google(\\..*)?")
                includeGroupByRegex("androidx(\\..*)?")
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

rootProject.name = "BoxMakingApp"

include(":app")
include(":core:common")
include(":core:database")
include(":core:designsystem")
include(":feature:templates")
include(":feature:customers")
include(":feature:invoices")
include(":feature:settings")
include(":feature:finance")
include(":feature:home")
