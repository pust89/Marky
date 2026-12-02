package com.pustovit.marky.convention

import org.gradle.api.Plugin
import org.gradle.api.Project

class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.multiplatform")
            pluginManager.apply("com.android.kotlin.multiplatform.library")

            configureKotlinMultiplatform()

            val catalog = libs
            dependencies.add(
                "commonTestImplementation",
                catalog.findLibrary("kotlin-test").get(),
            )
        }
    }
}
