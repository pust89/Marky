package com.pustovit.marky

import com.pustovit.marky.feature.pinlock.PinLockStore
import com.pustovit.marky.feature.pinlock.boundPinLockStore
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun pinLockPlatformModule(): Module = module {
    single<PinLockStore> { boundPinLockStore() }
}
