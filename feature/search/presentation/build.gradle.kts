plugins {
    alias(libs.plugins.convention.cmp.feature)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(projects.feature.search.domain)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.compose.components.resources)
        }
    }
}
