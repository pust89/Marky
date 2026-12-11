package com.pustovit.marky

import com.pustovit.marky.feature.pinlock.pinLockAndroidStoreModule
import org.koin.core.module.Module

actual fun pinLockPlatformModule(): Module = pinLockAndroidStoreModule
