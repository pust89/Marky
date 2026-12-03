package com.pustovit.marky.feature.search.data

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.feature.search.domain.SearchRepository
import kotlinx.coroutines.flow.Flow

class LocalSearchRepository(
    private val dataSource: NoteLocalDataSource,
) : SearchRepository {
    override fun observeSearch(query: String): Flow<Result<List<Note>, DataError.Local>> {
        return dataSource.observeSearch(query)
    }
}
