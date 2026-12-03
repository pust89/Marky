package com.pustovit.marky.feature.notes.data

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.feature.notes.domain.NoteRepository
import kotlinx.coroutines.flow.Flow

class NoteRepositoryImpl(
    private val dataSource: NoteLocalDataSource,
) : NoteRepository {
    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> {
        return dataSource.observeNotes()
    }
}
