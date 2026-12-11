package com.pustovit.marky

import com.pustovit.marky.feature.pinlock.PinLockBlob
import com.pustovit.marky.feature.pinlock.PinLockStore
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun pinLockPlatformModule(): Module = module {
    single<PinLockStore> { UnavailablePinLockStore() }
}

private class UnavailablePinLockStore : PinLockStore {
    override fun read(): PinLockBlob = PinLockBlob(bytes = null, unreadable = true)

    override fun write(bytes: ByteArray): Unit = unavailable()

    override fun clear(): Unit = unavailable()

    private fun unavailable(): Nothing {
        error(
            "Android PinLockStore needs androidx.security:security-crypto. " +
                "Its version is not in the catalog yet.",
        )
    }
}
