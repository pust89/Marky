package com.pustovit.marky.core.data.note

import com.pustovit.marky.core.database.NoteDao
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class RoomNoteDataSource(
    private val dao: NoteDao,
) : NoteLocalDataSource {
    override suspend fun getNotes(): Result<List<Note>, DataError.Local> {
        return try {
            Result.Success(dao.observeNotes().first().map { it.toNote() })
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun upsert(note: Note): EmptyResult<DataError.Local> {
        return try {
            dao.upsert(note.toNoteEntity())
            Result.Success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.Error(DataError.Local.UNKNOWN)
        }
    }
}
