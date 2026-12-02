package com.pustovit.marky.convention

import org.gradle.api.Plugin
import org.gradle.api.Project

class CmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.pustovit.marky.convention.cmp.library")

            val catalog = libs
            dependencies.add("commonMainImplementation", project(":core:presentation"))
            dependencies.add("commonMainImplementation", project(":core:designsystem"))
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("androidx-lifecycle-viewmodel").get(),
            )
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("androidx-lifecycle-viewmodelCompose").get(),
            )
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("androidx-lifecycle-runtimeCompose").get(),
            )
            dependencies.add(
                "commonMainImplementation",
                catalog.findLibrary("androidx-navigation-compose").get(),
            )
        }
    }
}
