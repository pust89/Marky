package com.pustovit.marky.feature.notes.data.note

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.feature.notes.domain.note.NoteRepository
import kotlinx.coroutines.flow.Flow

class NoteRepositoryImpl(
    private val dataSource: NoteLocalDataSource,
) : NoteRepository {
    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> {
        return dataSource.observeNotes()
    }

    override suspend fun getNote(id: String): Result<Note?, DataError.Local> {
        return dataSource.getNote(id)
    }

    override suspend fun upsert(note: Note): EmptyResult<DataError.Local> {
        return dataSource.upsert(note)
    }

    override suspend fun delete(id: String): EmptyResult<DataError.Local> {
        return dataSource.delete(id)
    }
}
