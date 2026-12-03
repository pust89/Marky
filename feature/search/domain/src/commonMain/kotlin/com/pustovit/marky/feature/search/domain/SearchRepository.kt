package com.pustovit.marky.feature.search.domain

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    fun observeSearch(query: String): Flow<Result<List<Note>, DataError.Local>>
}
