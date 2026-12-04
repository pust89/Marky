package com.pustovit.marky.feature.notes.presentation.notelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.feature.notes.domain.note.NoteRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NoteListViewModel(
    private val repository: NoteRepository,
    private val clock: Clock,
) : ViewModel() {
    private val _state = MutableStateFlow(NoteListState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeNotes()
                .collect { result ->
                    when (result) {
                        is Result.Success -> _state.update { current ->
                            result.data.toNoteListState(
                                nowEpochMillis = clock.now().toEpochMilliseconds(),
                                importError = current.importError,
                            )
                        }

                        is Result.Error -> Unit
                    }
                }
        }
    }
}
