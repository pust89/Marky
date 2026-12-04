package com.pustovit.marky.feature.notes.presentation.note

import kotlin.uuid.Uuid

fun interface NoteIds {
    fun next(): String
}

class RandomNoteIds : NoteIds {
    override fun next(): String = Uuid.random().toString()
}
