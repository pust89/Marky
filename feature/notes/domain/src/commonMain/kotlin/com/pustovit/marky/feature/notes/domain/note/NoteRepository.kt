package com.pustovit.marky.feature.notes.domain.note

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(): Flow<Result<List<Note>, DataError.Local>>

    suspend fun getNote(id: String): Result<Note?, DataError.Local>

    suspend fun upsert(note: Note): EmptyResult<DataError.Local>

    suspend fun delete(id: String): EmptyResult<DataError.Local>
}
