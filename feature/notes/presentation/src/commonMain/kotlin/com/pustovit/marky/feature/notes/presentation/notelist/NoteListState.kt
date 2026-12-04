package com.pustovit.marky.feature.notes.presentation.notelist

import androidx.compose.runtime.Stable
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.files.PickedFile
import com.pustovit.marky.core.presentation.ui.UiText
import com.pustovit.marky.feature.notes.presentation.markdown.MarkdownBlock
import com.pustovit.marky.feature.notes.presentation.markdown.parseNoteMarkdown

@Stable
data class NoteListState(
    val pinned: List<NoteCardUi> = emptyList(),
    val recent: List<NoteCardUi> = emptyList(),
    val importError: UiText? = null,
) {
    val isEmpty: Boolean
        get() = pinned.isEmpty() && recent.isEmpty()
}

data class NoteCardUi(
    val id: String,
    val title: String,
    val blocks: List<MarkdownBlock>,
    val editedAt: EditedAt,
    val pinned: Boolean,
)

sealed interface EditedAt {
    data class MinutesAgo(val minutes: Int) : EditedAt

    data class HoursAgo(val hours: Int) : EditedAt

    data object Yesterday : EditedAt

    data class Weekday(val day: NoteWeekday) : EditedAt

    data class FullDate(val year: Int, val month: Int, val day: Int) : EditedAt
}

sealed interface NoteListAction {
    data class ImportPicked(val file: PickedFile) : NoteListAction

    data object ImportFailed : NoteListAction
}

enum class NoteWeekday {
    Monday,
    Tuesday,
    Wednesday,
    Thursday,
    Friday,
    Saturday,
    Sunday,
}

internal fun List<Note>.toNoteListState(
    nowEpochMillis: Long,
    importError: UiText? = null,
): NoteListState {
    val pinned = ArrayList<NoteCardUi>()
    val recent = ArrayList<NoteCardUi>()
    for (note in this) {
        val card = note.toCard(nowEpochMillis)
        if (note.pinned) pinned += card else recent += card
    }
    return NoteListState(
        pinned = pinned,
        recent = recent,
        importError = importError,
    )
}

private fun Note.toCard(nowEpochMillis: Long): NoteCardUi {
    return NoteCardUi(
        id = id,
        title = title,
        blocks = parseNoteMarkdown(text),
        editedAt = editedAt(updatedAtEpochMillis, nowEpochMillis),
        pinned = pinned,
    )
}
