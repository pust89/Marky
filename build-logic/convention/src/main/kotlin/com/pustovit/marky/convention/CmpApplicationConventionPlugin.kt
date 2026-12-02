package com.pustovit.marky.convention

import org.gradle.api.Plugin
import org.gradle.api.Project

class CmpApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.multiplatform")
            pluginManager.apply("com.android.kotlin.multiplatform.library")
            pluginManager.apply("org.jetbrains.compose")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            configureKotlinMultiplatform()

            val catalog = libs
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-runtime").get())
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-foundation").get())
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-material3").get())
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-ui").get())
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("compose-components-resources").get(),
            )
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("compose-uiToolingPreview").get(),
            )
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("androidx-lifecycle-viewmodelCompose").get(),
            )
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("androidx-lifecycle-runtimeCompose").get(),
            )
            dependencies.add("androidMainImplementation", catalog.findLibrary("compose-uiTooling").get())
            dependencies.add(
                "androidMainImplementation",
                catalog.findLibrary("compose-uiToolingPreview").get(),
            )
            dependencies.add("androidRuntimeClasspath", catalog.findLibrary("compose-uiTooling").get())
            dependencies.add("commonTestImplementation", catalog.findLibrary("kotlin-test").get())
        }
    }
}
