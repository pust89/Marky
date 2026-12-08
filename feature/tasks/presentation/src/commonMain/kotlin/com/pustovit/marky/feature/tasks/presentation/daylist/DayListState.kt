package com.pustovit.marky.feature.tasks.presentation.daylist

import com.pustovit.marky.feature.tasks.domain.CalendarDay

data class DayRowUi(
    val date: String,
    val label: DayLabel,
    val doneCount: Int,
    val totalCount: Int,
)

data class DayListState(
    val today: CalendarDay,
    val todayRows: List<DayRowUi> = emptyList(),
    val upcoming: List<DayRowUi> = emptyList(),
    val earlier: List<DayRowUi> = emptyList(),
) {
    val isEmpty: Boolean
        get() = todayRows.isEmpty() && upcoming.isEmpty() && earlier.isEmpty()
}

sealed interface DayListAction {
    data class DatePicked(val day: CalendarDay) : DayListAction
}

sealed interface DayListEvent {
    data class OpenDay(val date: String) : DayListEvent
}
