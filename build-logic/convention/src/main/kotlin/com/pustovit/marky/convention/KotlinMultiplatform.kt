package com.pustovit.marky.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureKotlinMultiplatform() {
    val compileSdk = libs.findVersion("projectCompileSdkVersion").get().toString().toInt()
    val minSdk = libs.findVersion("projectMinSdkVersion").get().toString().toInt()
    val namespace = pathToPackageName()
    val frameworkName = pathToFrameworkName()

    extensions.configure(KotlinMultiplatformExtension::class.java) { kotlin ->
        listOf(
            kotlin.iosArm64(),
            kotlin.iosSimulatorArm64(),
        ).forEach { iosTarget ->
            iosTarget.binaries.framework {
                baseName = frameworkName
                isStatic = true
            }
        }

        val android = kotlin.extensions.getByName("android") as KotlinMultiplatformAndroidLibraryTarget
        android.namespace = namespace
        android.compileSdk = compileSdk
        android.minSdk = minSdk
        android.compilerOptions.jvmTarget.set(JvmTarget.JVM_11)
        android.androidResources {
            enable = true
        }
        android.withHostTest {
            isIncludeAndroidResources = true
        }
    }

    tasks.withType(Test::class.java).configureEach { test ->
        test.failOnNoDiscoveredTests.set(false)
        test.filter.excludeTestsMatching("*UiTest")
        test.filter.excludeTestsMatching("*IntegrationTest")
        test.filter.isFailOnNoMatchingTests = false
    }
}
