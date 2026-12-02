package com.pustovit.marky.core.database

import org.koin.dsl.module

actual val databasePlatformModule = module {
    single { databaseBuilder() }
}
