package com.pustovit.marky.core.domain.note

data class Note(
    val id: String,
    val title: String,
    val text: String,
    val pinned: Boolean,
    val updatedAtEpochMillis: Long,
)
