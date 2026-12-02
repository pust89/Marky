package com.pustovit.marky.feature.search.presentation

import androidx.compose.runtime.Stable
import com.pustovit.marky.core.domain.note.Note

@Stable
data class SearchState(
    val query: String = "",
    val results: List<SearchResultUi> = emptyList(),
    val isLoading: Boolean = false,
)

data class SearchResultUi(
    val id: String,
    val title: String,
    val snippet: String,
)

sealed interface SearchAction {
    data class QueryChanged(val query: String) : SearchAction
}

internal fun Note.toSearchResult(query: String): SearchResultUi {
    return SearchResultUi(
        id = id,
        title = title,
        snippet = searchSnippet(text, query),
    )
}
