package com.pustovit.marky.feature.pinlock.data

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val pinLocalDataSourceModule = module {
    single<PinLocalDataSource> { EncryptedPinLocalDataSource(androidContext()) }
}
