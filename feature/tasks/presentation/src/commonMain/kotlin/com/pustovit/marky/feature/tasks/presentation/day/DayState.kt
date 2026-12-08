package com.pustovit.marky.feature.tasks.presentation.day

import com.pustovit.marky.feature.tasks.domain.CalendarDay

data class DayTaskUi(
    val id: String,
    val firstLine: String,
    val text: String,
    val done: Boolean,
    val createdAtEpochMillis: Long,
)

data class DayState(
    val date: String = "",
    val today: CalendarDay = CalendarDay(1970, 1, 1),
    val tasks: List<DayTaskUi> = emptyList(),
) {
    val isEmpty: Boolean get() = tasks.isEmpty()
}

sealed interface DayAction {
    data class Toggle(val id: String) : DayAction
    data object Create : DayAction
}

sealed interface DayEvent {
    data class OpenTask(val date: String, val taskId: String) : DayEvent
}
