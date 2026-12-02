package com.pustovit.marky.feature.notes.data

import com.pustovit.marky.feature.notes.domain.NoteLocalDataSource
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val notesDataModule = module {
    singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }
}
