import org.jetbrains.kotlin.gradle.plugin.mpp.Framework
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.convention.cmp.application)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    targets.withType(KotlinNativeTarget::class.java).configureEach {
        binaries.withType(Framework::class.java).configureEach {
            linkerOpts("-framework", "Security")
            binaryOption("bundleId", "com.pustovit.marky.composeapp")
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(projects.core.domain)
            implementation(projects.core.data)
            implementation(projects.core.database)
            implementation(projects.core.files)
            implementation(projects.core.presentation)
            implementation(projects.core.designsystem)
            implementation(projects.feature.notes.domain)
            implementation(projects.feature.notes.data)
            implementation(projects.feature.notes.presentation)
            implementation(projects.feature.search.domain)
            implementation(projects.feature.search.data)
            implementation(projects.feature.search.presentation)
            implementation(projects.feature.tasks.domain)
            implementation(projects.feature.tasks.data)
            implementation(projects.feature.tasks.presentation)
            implementation(projects.feature.weather.presentation)
            implementation(projects.feature.pinlock.data)
            implementation(projects.feature.pinlock.presentation)
            implementation(projects.feature.settings)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.assertk)
        }
    }
}
