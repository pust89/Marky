package com.pustovit.marky

import com.pustovit.marky.feature.pinlock.PinLock
import org.koin.mp.KoinPlatform

fun notifyPinBackground() {
    sharedPinLock()?.onBackground()
}

fun notifyPinForeground() {
    sharedPinLock()?.onForeground()
}

private fun sharedPinLock(): PinLock? = KoinPlatform.getKoinOrNull()?.getOrNull<PinLock>()
