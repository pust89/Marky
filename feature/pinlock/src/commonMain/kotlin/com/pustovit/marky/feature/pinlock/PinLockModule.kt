package com.pustovit.marky.feature.pinlock

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val pinLockModule = module {
    single { PinLock(get()) }
    viewModelOf(::PinEntryViewModel)
}
