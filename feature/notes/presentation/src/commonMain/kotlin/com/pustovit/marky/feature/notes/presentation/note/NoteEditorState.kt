package com.pustovit.marky.feature.notes.presentation.note

import androidx.compose.runtime.Stable
import com.pustovit.marky.core.designsystem.component.EditMode
import com.pustovit.marky.core.designsystem.component.FormatAction
import com.pustovit.marky.core.presentation.ui.UiText
import com.pustovit.marky.feature.notes.presentation.markdown.MarkdownBlock

@Stable
data class NoteEditorState(
    val title: String = "",
    val text: String = "",
    val blocks: List<MarkdownBlock> = emptyList(),
    val mode: EditMode = EditMode.Preview,
    val pinned: Boolean = false,
    val selectionStart: Int = 0,
    val selectionEnd: Int = 0,
    val menuOpen: Boolean = false,
    val confirmDelete: Boolean = false,
    val ready: Boolean = false,
    val banner: UiText? = null,
) {
    val isBlank: Boolean get() = title.isBlank() && text.isBlank()
}

sealed interface NoteEditorAction {
    data class TitleChanged(val title: String) : NoteEditorAction

    data class TextChanged(
        val text: String,
        val selectionStart: Int,
        val selectionEnd: Int,
    ) : NoteEditorAction

    data class SelectionChanged(val start: Int, val end: Int) : NoteEditorAction

    data class ModeChanged(val mode: EditMode) : NoteEditorAction

    data class FormatClicked(val action: FormatAction) : NoteEditorAction

    data class CheckToggled(val index: Int) : NoteEditorAction

    data object MenuClicked : NoteEditorAction

    data object MenuDismissed : NoteEditorAction

    data object PinClicked : NoteEditorAction

    data object DeleteClicked : NoteEditorAction

    data object DeleteDismissed : NoteEditorAction

    data object DeleteConfirmed : NoteEditorAction

    data object Save : NoteEditorAction

    data object ExportFailed : NoteEditorAction
}

sealed interface NoteEditorEvent {
    data object Close : NoteEditorEvent
}
