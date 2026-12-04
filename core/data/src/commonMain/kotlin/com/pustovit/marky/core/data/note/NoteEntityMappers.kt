package com.pustovit.marky.core.data.note

import com.pustovit.marky.core.database.note.NoteEntity
import com.pustovit.marky.core.domain.note.Note

internal fun NoteEntity.toNote(): Note {
    return Note(
        id = id,
        title = title,
        text = text,
        pinned = pinned,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
}

internal fun Note.toNoteEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        text = text,
        pinned = pinned,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
}
