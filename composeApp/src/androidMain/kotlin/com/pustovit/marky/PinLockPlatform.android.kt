package com.pustovit.marky

import com.pustovit.marky.feature.pinlock.PinLockStore
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun pinLockPlatformModule(): Module = module {
    single<PinLockStore> {
        error(
            "Android PinLockStore needs androidx.security:security-crypto. " +
                "Its version is not in the catalog yet.",
        )
    }
}
