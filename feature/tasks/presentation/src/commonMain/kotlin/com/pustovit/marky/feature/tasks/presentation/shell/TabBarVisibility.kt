package com.pustovit.marky.feature.tasks.presentation.shell

enum class ShellScreen {
    DayList,
    Day,
    Task,
    NoteList,
    Note,
    Search,
}

fun tabBarVisible(screen: ShellScreen): Boolean {
    return when (screen) {
        ShellScreen.DayList, ShellScreen.NoteList -> true
        ShellScreen.Day, ShellScreen.Task, ShellScreen.Note, ShellScreen.Search -> false
    }
}

fun shellScreenOf(
    dayList: Boolean,
    day: Boolean,
    task: Boolean,
    noteList: Boolean,
    note: Boolean,
    search: Boolean,
): ShellScreen? {
    return when {
        dayList -> ShellScreen.DayList
        day -> ShellScreen.Day
        task -> ShellScreen.Task
        noteList -> ShellScreen.NoteList
        note -> ShellScreen.Note
        search -> ShellScreen.Search
        else -> null
    }
}
