plugins {
    alias(libs.plugins.convention.kmp.library)
}

kotlin {
    sourceSets {
        commonTest.dependencies {
            implementation(libs.assertk)
        }
    }
}
