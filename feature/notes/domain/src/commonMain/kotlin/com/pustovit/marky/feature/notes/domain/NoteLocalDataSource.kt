package com.pustovit.marky.feature.notes.domain

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Note
import com.pustovit.marky.core.domain.Result

interface NoteLocalDataSource {
    suspend fun getNotes(): Result<List<Note>, DataError.Local>

    suspend fun upsert(note: Note): EmptyResult<DataError.Local>
}
