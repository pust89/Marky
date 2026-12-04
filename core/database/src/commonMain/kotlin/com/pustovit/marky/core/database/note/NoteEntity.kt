package com.pustovit.marky.core.database.note

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val text: String,
    val pinned: Boolean,
    val updatedAtEpochMillis: Long,
)
