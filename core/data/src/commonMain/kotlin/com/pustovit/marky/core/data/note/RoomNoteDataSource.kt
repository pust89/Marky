package com.pustovit.marky.core.data.note

import com.pustovit.marky.core.data.utill.safeDbCall
import com.pustovit.marky.core.data.utill.safeDbFlow
import com.pustovit.marky.core.database.NoteDao
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CancellationException

class RoomNoteDataSource(
    private val dao: NoteDao,
) : NoteLocalDataSource {
//        override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> = flow<Result<List<Note>, DataError.Local>> {
//            emitAll(
//                dao.observeNotes().map { notes ->
//                    Result.Success(notes.map { it.toNote() })
//                },
//            )
//        }.catch { error ->
//            if (error is CancellationException) throw error
//            emit(Result.Error(DataError.Local.UNKNOWN))
//        }
    //
    //    override fun observeSearch(query: String): Flow<Result<List<Note>, DataError.Local>> {
    //        if (query.isBlank()) return flowOf(Result.Success(emptyList()))
    //        return flow<Result<List<Note>, DataError.Local>> {
    //            emitAll(
    //                dao.observeSearch(query).map { notes ->
    //                    Result.Success(notes.map { it.toNote() })
    //                },
    //            )
    //        }.catch { error ->
    //            if (error is CancellationException) throw error
    //            emit(Result.Error(DataError.Local.UNKNOWN))
    //        }
    //    }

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

    override suspend fun upsert(note: Note): EmptyResult<DataError.Local> {
        return safeDbCall {
            dao.upsert(note.toNoteEntity())
            Result.Success(Unit)
        }
    }
}
