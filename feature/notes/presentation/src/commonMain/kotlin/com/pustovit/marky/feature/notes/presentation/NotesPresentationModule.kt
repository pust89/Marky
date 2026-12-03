package com.pustovit.marky.feature.notes.presentation

import kotlin.time.Clock
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val notesPresentationModule = module {
    single<Clock> { Clock.System }
    viewModelOf(::NoteListViewModel)
}
