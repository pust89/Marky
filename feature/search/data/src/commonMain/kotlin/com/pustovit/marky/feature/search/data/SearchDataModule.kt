package com.pustovit.marky.feature.search.data

import com.pustovit.marky.feature.search.domain.SearchRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val searchDataModule = module {
    singleOf(::LocalSearchRepository) { bind<SearchRepository>() }
}
