package com.pustovit.marky.feature.notes.domain

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(): Flow<Result<List<Note>, DataError.Local>>
}
