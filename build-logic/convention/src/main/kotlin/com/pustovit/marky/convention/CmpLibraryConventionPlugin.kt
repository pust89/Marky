package com.pustovit.marky.convention

import org.gradle.api.Plugin
import org.gradle.api.Project

class CmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.pustovit.marky.convention.kmp.library")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            pluginManager.apply("org.jetbrains.compose")

            val catalog = libs
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-runtime").get())
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-foundation").get())
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-material3").get())
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-ui").get())
            dependencies.add("commonMainImplementation", catalog.findLibrary("compose-uiToolingPreview").get())
            dependencies.add("androidMainImplementation", catalog.findLibrary("compose-uiTooling").get())
            dependencies.add("androidMainImplementation", catalog.findLibrary("compose-uiToolingPreview").get())
            dependencies.add("androidRuntimeClasspath", catalog.findLibrary("compose-uiTooling").get())
        }
    }
}
