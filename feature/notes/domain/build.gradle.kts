plugins {
    alias(libs.plugins.convention.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.domain)
            implementation(libs.kotlinx.coroutines.core)
            // api(libs.kotlinx.coroutines.core) уже есть в build.gradle.kts(:core:domain)
            // но из-за бага студии() NoteRepository Flow не импортится, хотя проект собирается и работает
            /*
            Проблема не в синтаксисе ваших build.gradle.kts файлов,
             а в архитектурных особенностях KMP.
             Механизм api в commonMain не гарантирует транзитивную видимость для других KMP-модулей из-за раздельной
             компиляции. Явное добавление libs.kotlinx.coroutines.core
             в commonMain фича-модуля — это правильное и стабильное решение,
             которое устранит ошибку Unresolved reference: Flow.
             */
        }
    }
}
