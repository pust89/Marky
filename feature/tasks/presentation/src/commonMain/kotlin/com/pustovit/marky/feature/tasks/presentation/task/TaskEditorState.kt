package com.pustovit.marky.feature.tasks.presentation.task

data class TaskEditorState(
    val text: String = "",
    val selectionStart: Int = 0,
    val selectionEnd: Int = 0,
    val confirmDelete: Boolean = false,
    val ready: Boolean = false,
) {
    val firstLine: String get() = text.substringBefore('\n')
}

sealed interface TaskAction {
    data class TextChanged(val text: String, val selectionStart: Int, val selectionEnd: Int) : TaskAction
    data class SelectionChanged(val start: Int, val end: Int) : TaskAction
    data object DeleteClicked : TaskAction
    data object DeleteDismissed : TaskAction
    data object DeleteConfirmed : TaskAction
    data object Save : TaskAction
}

sealed interface TaskEditorEvent {
    data object Close : TaskEditorEvent
}

fun interface TaskClock {
    fun nowMillis(): Long
}

fun interface TaskIds {
    fun next(): String
}
