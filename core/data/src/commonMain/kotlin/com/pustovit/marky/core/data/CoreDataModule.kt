package com.pustovit.marky.core.data

import com.pustovit.marky.core.domain.NoteLocalDataSource
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }
}
