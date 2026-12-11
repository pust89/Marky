package com.pustovit.marky

import com.pustovit.marky.core.domain.pinlock.PinRepository
import org.koin.mp.KoinPlatform

fun notifyPinBackground() {
    sharedPinRepository()?.onBackground()
}

fun notifyPinForeground() {
    sharedPinRepository()?.onForeground()
}

private fun sharedPinRepository(): PinRepository? =
    KoinPlatform.getKoinOrNull()?.getOrNull<PinRepository>()
