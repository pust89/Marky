plugins {
    `java-gradle-plugin`
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.androidx.room.gradlePlugin)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "com.pustovit.marky.convention.android.application"
            implementationClass = "com.pustovit.marky.convention.AndroidApplicationConventionPlugin"
        }
        register("cmpApplication") {
            id = "com.pustovit.marky.convention.cmp.application"
            implementationClass = "com.pustovit.marky.convention.CmpApplicationConventionPlugin"
        }
        register("kmpLibrary") {
            id = "com.pustovit.marky.convention.kmp.library"
            implementationClass = "com.pustovit.marky.convention.KmpLibraryConventionPlugin"
        }
        register("cmpLibrary") {
            id = "com.pustovit.marky.convention.cmp.library"
            implementationClass = "com.pustovit.marky.convention.CmpLibraryConventionPlugin"
        }
        register("cmpFeature") {
            id = "com.pustovit.marky.convention.cmp.feature"
            implementationClass = "com.pustovit.marky.convention.CmpFeatureConventionPlugin"
        }
        register("room") {
            id = "com.pustovit.marky.convention.room"
            implementationClass = "com.pustovit.marky.convention.RoomConventionPlugin"
        }
    }
}

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}
