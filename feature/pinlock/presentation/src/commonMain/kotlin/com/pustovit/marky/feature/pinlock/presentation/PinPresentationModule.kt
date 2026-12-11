package com.pustovit.marky.feature.pinlock.presentation

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val pinPresentationModule = module {
    viewModelOf(::PinEntryViewModel)
}
