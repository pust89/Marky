package com.pustovit.marky.core.data.note

import com.pustovit.marky.core.data.utill.safeDbCall
import com.pustovit.marky.core.data.utill.safeDbFlow
import com.pustovit.marky.core.database.note.NoteDao
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class RoomNoteDataSource(
    private val dao: NoteDao,
) : NoteLocalDataSource {

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> = safeDbFlow {
        dao.observeNotes()
            .map { notes ->
                notes.map {
                    it.toNote()
                }
            }
    }

    override fun observeSearch(query: String): Flow<Result<List<Note>, DataError.Local>> {
        if (query.isBlank()) return flowOf(Result.Success(emptyList()))
        return safeDbFlow {
            dao.observeSearch(query = query)
                .map { notes ->
                    notes.map {
                        it.toNote()
                    }
                }
        }
    }

    override suspend fun getNotes(): Result<List<Note>, DataError.Local> {
        return safeDbCall {
            Result.Success(dao.observeNotes().first().map { it.toNote() })
        }
    }

    override suspend fun getNote(id: String): Result<Note?, DataError.Local> {
        return safeDbCall {
            Result.Success(dao.getById(id)?.toNote())
        }
    }

    override suspend fun upsert(note: Note): EmptyResult<DataError.Local> {
        return safeDbCall {
            dao.upsert(note.toNoteEntity())
            Result.Success(Unit)
        }
    }

    override suspend fun delete(id: String): EmptyResult<DataError.Local> {
        return safeDbCall {
            dao.deleteById(id)
            Result.Success(Unit)
        }
    }
}
