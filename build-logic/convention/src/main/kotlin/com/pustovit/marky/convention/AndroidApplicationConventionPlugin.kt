package com.pustovit.marky.convention

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            val catalog = libs
            val compileSdk = catalog.findVersion("projectCompileSdkVersion").get().toString().toInt()
            val minSdk = catalog.findVersion("projectMinSdkVersion").get().toString().toInt()
            val targetSdk = catalog.findVersion("projectTargetSdkVersion").get().toString().toInt()
            val applicationId = catalog.findVersion("projectApplicationId").get().toString()
            val versionCode = catalog.findVersion("projectVersionCode").get().toString().toInt()
            val versionName = catalog.findVersion("projectVersionName").get().toString()

            extensions.configure(ApplicationExtension::class.java) { android ->
                android.namespace = "com.pustovit.marky"
                android.compileSdk = compileSdk
                android.defaultConfig {
                    this.applicationId = applicationId
                    this.minSdk = minSdk
                    this.targetSdk = targetSdk
                    this.versionCode = versionCode
                    this.versionName = versionName
                }
                android.packaging {
                    resources.excludes.add("/META-INF/{AL2.0,LGPL2.1}")
                }
                android.buildTypes.getByName("release").isMinifyEnabled = false
                android.compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
            }

            extensions.configure(KotlinAndroidProjectExtension::class.java) { kotlin ->
                kotlin.compilerOptions.jvmTarget.set(JvmTarget.JVM_11)
            }
        }
    }
}
