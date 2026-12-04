package com.pustovit.marky.feature.notes.presentation.notelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.files.PickedFile
import com.pustovit.marky.core.presentation.ui.UiText
import com.pustovit.marky.feature.notes.domain.NoteRepository
import com.pustovit.marky.feature.notes.presentation.note.NoteIds
import kotlin.text.CharacterCodingException
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import marky.feature.notes.presentation.generated.resources.Res
import marky.feature.notes.presentation.generated.resources.import_failed

class NoteListViewModel(
    private val repository: NoteRepository,
    private val clock: Clock,
    private val ids: NoteIds,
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

    fun onAction(action: NoteListAction) {
        when (action) {
            is NoteListAction.ImportPicked -> import(action.file)
            NoteListAction.ImportFailed -> showImportError()
        }
    }

    private fun import(file: PickedFile) {
        val text = markdownText(file.bytes)
        if (text == null) {
            showImportError()
            return
        }
        val note = Note(
            id = ids.next(),
            title = titleFromMarkdownFileName(file.name),
            text = text,
            pinned = false,
            updatedAtEpochMillis = clock.now().toEpochMilliseconds(),
        )
        viewModelScope.launch {
            when (repository.upsert(note)) {
                is Result.Success -> _state.update { it.copy(importError = null) }
                is Result.Error -> showImportError()
            }
        }
    }

    private fun showImportError() {
        _state.update { it.copy(importError = UiText.Resource(Res.string.import_failed)) }
    }
}

internal fun titleFromMarkdownFileName(name: String): String {
    val base = name.substringAfterLast('/').substringAfterLast('\\').trim()
    val withoutExtension = when {
        base.endsWith(".markdown", ignoreCase = true) -> base.dropLast(".markdown".length)
        base.endsWith(".md", ignoreCase = true) -> base.dropLast(".md".length)
        else -> base
    }
    return withoutExtension.trim()
}

private fun markdownText(bytes: ByteArray): String? {
    val text = try {
        bytes.decodeToString(throwOnInvalidSequence = true)
    } catch (_: CharacterCodingException) {
        return null
    }
    return text.removePrefix("\uFEFF")
}
