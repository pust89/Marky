package com.pustovit.marky.feature.pinlock.data

import com.pustovit.marky.core.domain.pinlock.PinRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val pinDataModule = module {
    includes(pinLocalDataSourceModule)
    singleOf(::LocalPinRepository) { bind<PinRepository>() }
}
