package com.pustovit.marky.convention

import androidx.room.gradle.RoomExtension
import org.gradle.api.Plugin
import org.gradle.api.Project

class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")
            pluginManager.apply("androidx.room")

            extensions.configure(RoomExtension::class.java) { room ->
                room.schemaDirectory("$projectDir/schemas")
            }

            val catalog = libs
            val compiler = catalog.findLibrary("androidx-room-compiler").get()
            dependencies.add("commonMainApi", catalog.findLibrary("androidx-room-runtime").get())
            dependencies.add("commonMainApi", catalog.findLibrary("androidx-sqlite-bundled").get())
            dependencies.add("kspAndroid", compiler)
            dependencies.add("kspIosArm64", compiler)
            dependencies.add("kspIosSimulatorArm64", compiler)
        }
    }
}
