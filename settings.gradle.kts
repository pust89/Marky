rootProject.name = "Marky"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":composeApp")
include(":androidApp")
include(":core:domain")
include(":core:data")
include(":core:database")
include(":core:files")
include(":core:presentation")
include(":core:designsystem")
include(":feature:notes:domain")
include(":feature:notes:data")
include(":feature:notes:presentation")
include(":feature:search:domain")
include(":feature:search:data")
include(":feature:search:presentation")
include(":feature:tasks:domain")
include(":feature:tasks:data")
include(":feature:tasks:presentation")
include(":feature:weather:presentation")
include(":feature:settings")
include(":feature:pinlock:data")
include(":feature:pinlock:presentation")
