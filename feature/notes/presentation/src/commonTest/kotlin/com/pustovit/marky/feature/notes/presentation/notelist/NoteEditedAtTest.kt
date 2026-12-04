package com.pustovit.marky.feature.notes.presentation.notelist

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.presentation.ui.UiText
import com.pustovit.marky.feature.notes.presentation.markdown.parseNoteMarkdown
import kotlin.test.Test

class NoteEditedAtTest {
    @Test
    fun `epoch day zero is 1 January 1970`() {
        assertThat(civilDate(0)).isEqualTo(CivilDate(year = 1970, month = 1, day = 1))
    }

    @Test
    fun `the day before the epoch is 31 December 1969`() {
        assertThat(civilDate(-1)).isEqualTo(CivilDate(year = 1969, month = 12, day = 31))
    }

    @Test
    fun `1972-02-29 is a leap day`() {
        assertThat(civilDate(789)).isEqualTo(CivilDate(year = 1972, month = 2, day = 29))
    }

    @Test
    fun `the epoch day is a Thursday`() {
        assertThat(noteWeekday(0)).isEqualTo(NoteWeekday.Thursday)
    }

    @Test
    fun `two hours on the same day is hours ago`() {
        assertThat(editedAt(at(day = 10, hour = 13), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.HoursAgo(2))
    }

    @Test
    fun `sixty minutes is one hour`() {
        assertThat(editedAt(at(day = 10, hour = 14), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.HoursAgo(1))
    }

    @Test
    fun `fifty nine minutes stays in minutes`() {
        assertThat(editedAt(at(day = 10, hour = 14, minute = 1), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.MinutesAgo(59))
    }

    @Test
    fun `an edit at the same instant is zero minutes ago`() {
        val now = at(day = 10, hour = 15)
        assertThat(editedAt(now, now)).isEqualTo(EditedAt.MinutesAgo(0))
    }

    @Test
    fun `crossing midnight is yesterday even inside one hour`() {
        assertThat(editedAt(at(day = 9, hour = 23, minute = 30), at(day = 10, minute = 30)))
            .isEqualTo(EditedAt.Yesterday)
    }

    @Test
    fun `the previous calendar day is yesterday`() {
        assertThat(editedAt(at(day = 9, hour = 15), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.Yesterday)
    }

    @Test
    fun `two to six days ago use the weekday`() {
        assertThat(editedAt(at(day = 8), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.Weekday(NoteWeekday.Friday))
        assertThat(editedAt(at(day = 4), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.Weekday(NoteWeekday.Monday))
    }

    @Test
    fun `seven days ago is a full date`() {
        assertThat(editedAt(at(day = 3), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.FullDate(year = 1970, month = 1, day = 4))
    }

    @Test
    fun `a future timestamp is zero minutes ago`() {
        assertThat(editedAt(at(day = 10, hour = 16), at(day = 10, hour = 15)))
            .isEqualTo(EditedAt.MinutesAgo(0))
    }

    @Test
    fun `a timestamp before the epoch still formats`() {
        assertThat(editedAt(at(day = -2), at(day = 10))).isEqualTo(
            EditedAt.FullDate(year = 1969, month = 12, day = 30),
        )
    }

    @Test
    fun `long min timestamp does not throw`() {
        editedAt(updatedAtEpochMillis = Long.MIN_VALUE, nowEpochMillis = 0L)
    }

    @Test
    fun `pinned notes stay above recent notes in the given order`() {
        val now = at(day = 10, hour = 15)
        val notes = listOf(
            note(id = "older-pin", pinned = true, at = at(day = 8)),
            note(id = "newer-pin", pinned = true, at = at(day = 9)),
            note(id = "market", pinned = false, at = at(day = 10, hour = 13)),
            note(id = "bread", pinned = false, at = at(day = 4)),
        )

        val state = notes.toNoteListState(now, importError = UiText.DynamicString("kept"))

        assertThat(state.pinned.map { it.id }).isEqualTo(listOf("older-pin", "newer-pin"))
        assertThat(state.recent.map { it.id }).isEqualTo(listOf("market", "bread"))
        assertThat(state.recent.first().editedAt).isEqualTo(EditedAt.HoursAgo(2))
        assertThat(state.recent.last().editedAt).isEqualTo(EditedAt.Weekday(NoteWeekday.Monday))
        assertThat(state.importError).isEqualTo(UiText.DynamicString("kept"))
    }

    @Test
    fun `a card keeps the same markdown blocks as the note screen`() {
        val text = "The **riverside** opens\n\n- Cash"
        val notes = listOf(
            Note(
                id = "market",
                title = "Weekend",
                text = text,
                pinned = false,
                updatedAtEpochMillis = 0L,
            ),
        )

        assertThat(notes.toNoteListState(0L).recent.single().blocks)
            .isEqualTo(parseNoteMarkdown(text))
    }

    @Test
    fun `an empty list has no sections`() {
        assertThat(emptyList<Note>().toNoteListState(0L).isEmpty).isEqualTo(true)
    }
}

private fun at(day: Long, hour: Int = 0, minute: Int = 0): Long {
    return day * DAY_MILLIS + hour * 3_600_000L + minute * 60_000L
}

private fun note(id: String, pinned: Boolean, at: Long): Note {
    return Note(
        id = id,
        title = id,
        text = "Text",
        pinned = pinned,
        updatedAtEpochMillis = at,
    )
}
