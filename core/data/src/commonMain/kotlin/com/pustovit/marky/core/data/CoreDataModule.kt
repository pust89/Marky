package com.pustovit.marky.core.data

import com.pustovit.marky.core.data.note.RoomNoteDataSource
import com.pustovit.marky.core.data.task.RoomTaskDataSource
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.core.domain.task.TaskLocalDataSource
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    singleOf(::RoomNoteDataSource) { bind<NoteLocalDataSource>() }
    singleOf(::RoomTaskDataSource) { bind<TaskLocalDataSource>() }
}
