package com.pustovit.marky.feature.notes.presentation.note

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.designsystem.component.EditMode
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.presentation.ui.UiText
import com.pustovit.marky.feature.notes.domain.note.NoteRepository
import com.pustovit.marky.feature.notes.presentation.markdown.applyMarkdownFormat
import com.pustovit.marky.feature.notes.presentation.markdown.parseNoteMarkdown
import com.pustovit.marky.feature.notes.presentation.markdown.toggleNoteCheckbox
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import marky.feature.notes.presentation.generated.resources.Res
import marky.feature.notes.presentation.generated.resources.delete_failed
import marky.feature.notes.presentation.generated.resources.export_failed
import marky.feature.notes.presentation.generated.resources.open_failed
import marky.feature.notes.presentation.generated.resources.save_failed

class NoteViewModel(
    private val repository: NoteRepository,
    private val savedStateHandle: SavedStateHandle,
    private val clock: Clock,
    private val ids: NoteIds,
) : ViewModel() {
    private val _state = MutableStateFlow(NoteEditorState())
    val state = _state.asStateFlow()

    private val _events = Channel<NoteEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val writes = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val writeLock = Mutex()
    private var persistedId: String? = null
    private var revision = 0
    private var writtenRevision = 0
    private var removed = false
    private var latest: Draft? = null

    init {
        val routeId = savedStateHandle.get<String>(NOTE_ID).orEmpty()
        if (savedStateHandle.contains(DRAFT_TITLE)) {
            restoreDraft(routeId)
        } else if (routeId.isEmpty()) {
            _state.update { it.copy(mode = EditMode.Edit, ready = true) }
        } else {
            viewModelScope.launch { load(routeId) }
        }
    }

    fun onAction(action: NoteEditorAction) {
        when (action) {
            is NoteEditorAction.TitleChanged -> updateDraft(save = true) { it.copy(title = action.title) }
            is NoteEditorAction.TextChanged -> updateDraft(save = true) {
                it.copy(
                    text = action.text,
                    selectionStart = action.selectionStart.coerceIn(0, action.text.length),
                    selectionEnd = action.selectionEnd.coerceIn(0, action.text.length),
                    blocks = parseNoteMarkdown(action.text),
                )
            }
            is NoteEditorAction.SelectionChanged -> {
                _state.update {
                    it.copy(
                        selectionStart = action.start.coerceIn(0, it.text.length),
                        selectionEnd = action.end.coerceIn(0, it.text.length),
                    )
                }
                rememberDraft(_state.value)
            }
            is NoteEditorAction.ModeChanged -> updateDraft(save = false) { it.copy(mode = action.mode) }
            is NoteEditorAction.FormatClicked -> format(action)
            is NoteEditorAction.CheckToggled -> toggle(action.index)
            NoteEditorAction.MenuClicked -> _state.update { it.copy(menuOpen = !it.menuOpen) }
            NoteEditorAction.MenuDismissed -> _state.update { it.copy(menuOpen = false) }
            NoteEditorAction.PinClicked -> updateDraft(save = true) {
                it.copy(pinned = !it.pinned, menuOpen = false)
            }
            NoteEditorAction.DeleteClicked -> _state.update { it.copy(menuOpen = false, confirmDelete = true) }
            NoteEditorAction.DeleteDismissed -> _state.update { it.copy(confirmDelete = false) }
            NoteEditorAction.DeleteConfirmed -> delete()
            NoteEditorAction.Save -> enqueueSave()
            NoteEditorAction.ExportFailed -> _state.update {
                it.copy(menuOpen = false, banner = UiText.Resource(Res.string.export_failed))
            }
        }
    }

    override fun onCleared() {
        val draft = latest
        if (draft != null && !removed) {
            writes.launch {
                try {
                    write(draft)
                } finally {
                    writes.cancel()
                }
            }
        } else {
            writes.cancel()
        }
    }

    private suspend fun load(id: String) {
        when (val result = repository.getNote(id)) {
            is Result.Success -> {
                val note = result.data
                persistedId = note?.id ?: id
                savedStateHandle[PERSISTED_ID] = persistedId
                val title = note?.title.orEmpty()
                val text = note?.text.orEmpty()
                _state.update {
                    it.copy(
                        title = title,
                        text = text,
                        pinned = note?.pinned == true,
                        blocks = parseNoteMarkdown(text),
                        mode = EditMode.Preview,
                        ready = true,
                    )
                }
                rememberDraft(_state.value)
            }
            is Result.Error -> _state.update {
                it.copy(ready = true, mode = EditMode.Preview, banner = UiText.Resource(Res.string.open_failed))
            }
        }
    }

    private fun restoreDraft(routeId: String) {
        val title = savedStateHandle.get<String>(DRAFT_TITLE).orEmpty()
        val text = savedStateHandle.get<String>(DRAFT_TEXT).orEmpty()
        val pinned = savedStateHandle.get<Boolean>(DRAFT_PINNED) == true
        val mode = savedStateHandle.get<String>(DRAFT_MODE)
            ?.let { value -> runCatching { EditMode.valueOf(value) }.getOrNull() }
            ?: if (routeId.isEmpty()) EditMode.Edit else EditMode.Preview
        persistedId = savedStateHandle.get<String>(PERSISTED_ID) ?: routeId.takeIf { it.isNotEmpty() }
        _state.update {
            it.copy(
                title = title,
                text = text,
                pinned = pinned,
                blocks = parseNoteMarkdown(text),
                mode = mode,
                selectionStart = (savedStateHandle.get<Int>(SELECTION_START) ?: text.length).coerceIn(0, text.length),
                selectionEnd = (savedStateHandle.get<Int>(SELECTION_END) ?: text.length).coerceIn(0, text.length),
                ready = true,
            )
        }
    }

    private fun format(action: NoteEditorAction.FormatClicked) {
        val current = _state.value
        val edit = applyMarkdownFormat(
            text = current.text,
            selectionStart = current.selectionStart,
            selectionEnd = current.selectionEnd,
            action = action.action,
        )
        updateDraft(save = true) {
            it.copy(
                text = edit.text,
                selectionStart = edit.selectionStart.coerceIn(0, edit.text.length),
                selectionEnd = edit.selectionEnd.coerceIn(0, edit.text.length),
                blocks = parseNoteMarkdown(edit.text),
            )
        }
    }

    private fun toggle(index: Int) {
        val updated = toggleNoteCheckbox(_state.value.text, index)
        updateDraft(save = true) {
            it.copy(text = updated, blocks = parseNoteMarkdown(updated))
        }
    }

    private fun delete() {
        val id = persistedId
        if (id == null) {
            removed = true
            latest = null
            viewModelScope.launch { _events.send(NoteEditorEvent.Close) }
            return
        }
        viewModelScope.launch {
            when (repository.delete(id)) {
                is Result.Success -> {
                    removed = true
                    latest = null
                    persistedId = null
                    _events.send(NoteEditorEvent.Close)
                }
                is Result.Error -> _state.update {
                    it.copy(confirmDelete = false, banner = UiText.Resource(Res.string.delete_failed))
                }
            }
        }
    }

    private fun updateDraft(save: Boolean, transform: (NoteEditorState) -> NoteEditorState) {
        _state.update { transform(it).copy(banner = null) }
        rememberDraft(_state.value)
        if (save) enqueueSave()
    }

    private fun rememberDraft(current: NoteEditorState) {
        savedStateHandle[DRAFT_TITLE] = current.title
        savedStateHandle[DRAFT_TEXT] = current.text
        savedStateHandle[DRAFT_PINNED] = current.pinned
        savedStateHandle[DRAFT_MODE] = current.mode.name
        savedStateHandle[SELECTION_START] = current.selectionStart
        savedStateHandle[SELECTION_END] = current.selectionEnd
    }

    private fun enqueueSave() {
        val current = _state.value
        val blank = current.title.isBlank() && current.text.isBlank()
        val existing = persistedId
        if (existing == null && blank) return
        val id = existing ?: ids.next().also { created ->
            persistedId = created
            savedStateHandle[PERSISTED_ID] = created
        }
        revision += 1
        val draft = Draft(
            revision = revision,
            id = id,
            title = current.title,
            text = current.text,
            pinned = current.pinned,
        )
        latest = draft
        writes.launch { write(draft) }
    }

    private suspend fun write(draft: Draft) {
        if (removed || draft.revision < writtenRevision) return
        withContext(NonCancellable) {
            writeLock.withLock {
                if (removed || draft.revision < writtenRevision) return@withLock
                val note = Note(
                    id = draft.id,
                    title = draft.title,
                    text = draft.text,
                    pinned = draft.pinned,
                    updatedAtEpochMillis = clock.now().toEpochMilliseconds(),
                )
                when (repository.upsert(note)) {
                    is Result.Success -> {
                        writtenRevision = maxOf(writtenRevision, draft.revision)
                        _state.update { current ->
                            if (current.banner.isSaveFailure()) current.copy(banner = null) else current
                        }
                    }
                    is Result.Error -> {
                        writtenRevision = maxOf(writtenRevision, draft.revision)
                        _state.update { it.copy(banner = UiText.Resource(Res.string.save_failed)) }
                    }
                }
            }
        }
    }

    private fun UiText?.isSaveFailure(): Boolean {
        return this is UiText.Resource && id == Res.string.save_failed
    }

    private data class Draft(
        val revision: Int,
        val id: String,
        val title: String,
        val text: String,
        val pinned: Boolean,
    )

    private companion object {
        const val NOTE_ID = "noteId"
        const val PERSISTED_ID = "persistedId"
        const val DRAFT_TITLE = "draftTitle"
        const val DRAFT_TEXT = "draftText"
        const val DRAFT_PINNED = "draftPinned"
        const val DRAFT_MODE = "draftMode"
        const val SELECTION_START = "selectionStart"
        const val SELECTION_END = "selectionEnd"
    }
}
