package com.pustovit.marky.core.database

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val databasePlatformModule = module {
    single { databaseBuilder(androidContext()) }
}
