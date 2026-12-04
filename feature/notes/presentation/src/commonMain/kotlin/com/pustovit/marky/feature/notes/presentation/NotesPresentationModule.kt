package com.pustovit.marky.feature.notes.presentation

import kotlin.time.Clock
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val notesPresentationModule = module {
    single<Clock> { Clock.System }
    singleOf(::RandomNoteIds) { bind<NoteIds>() }
    viewModelOf(::NoteListViewModel)
    viewModelOf(::NoteViewModel)
}
