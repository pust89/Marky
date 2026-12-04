package com.pustovit.marky.core.domain.note

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.flow.Flow

interface NoteLocalDataSource {
    fun observeNotes(): Flow<Result<List<Note>, DataError.Local>>

    fun observeSearch(query: String): Flow<Result<List<Note>, DataError.Local>>

    suspend fun getNotes(): Result<List<Note>, DataError.Local>

    suspend fun getNote(id: String): Result<Note?, DataError.Local>

    suspend fun upsert(note: Note): EmptyResult<DataError.Local>

    suspend fun delete(id: String): EmptyResult<DataError.Local>
}
