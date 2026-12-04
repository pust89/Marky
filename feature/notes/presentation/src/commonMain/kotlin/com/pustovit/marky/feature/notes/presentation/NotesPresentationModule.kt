package com.pustovit.marky.feature.notes.presentation

import com.pustovit.marky.feature.notes.presentation.note.NoteIds
import com.pustovit.marky.feature.notes.presentation.note.NoteViewModel
import com.pustovit.marky.feature.notes.presentation.note.RandomNoteIds
import com.pustovit.marky.feature.notes.presentation.notelist.NoteListViewModel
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
