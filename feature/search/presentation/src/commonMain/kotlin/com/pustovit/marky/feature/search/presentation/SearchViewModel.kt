package com.pustovit.marky.feature.search.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.feature.search.domain.SearchRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: SearchRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _state = MutableStateFlow(SearchState())
    val state = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        val restored = savedStateHandle.get<String>(QUERY_KEY).orEmpty()
        if (restored.isNotEmpty()) onQueryChanged(restored)
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.QueryChanged -> onQueryChanged(action.query)
        }
    }

    private fun onQueryChanged(query: String) {
        savedStateHandle[QUERY_KEY] = query
        searchJob?.cancel()
        searchJob = null
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _state.update { it.copy(query = query, results = emptyList(), isLoading = false) }
            return
        }
        _state.update { it.copy(query = query, results = emptyList(), isLoading = true) }
        searchJob = viewModelScope.launch {
            repository.observeSearch(trimmed).collect { result ->
                when (result) {
                    is Result.Success -> _state.update { current ->
                        if (current.query.trim() != trimmed) {
                            current
                        } else {
                            current.copy(
                                isLoading = false,
                                results = result.data.map { it.toSearchResult(trimmed) },
                            )
                        }
                    }
                    is Result.Error -> _state.update { current ->
                        if (current.query.trim() != trimmed) {
                            current
                        } else {
                            current.copy(isLoading = false, results = emptyList())
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val QUERY_KEY = "query"
    }
}
