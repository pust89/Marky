package com.pustovit.marky.feature.notes.data

import com.pustovit.marky.core.database.NoteEntity
import com.pustovit.marky.core.domain.Note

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
