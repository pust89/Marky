package com.pustovit.marky.core.domain

interface NoteLocalDataSource {
    suspend fun getNotes(): Result<List<Note>, DataError.Local>

    suspend fun upsert(note: Note): EmptyResult<DataError.Local>
}
