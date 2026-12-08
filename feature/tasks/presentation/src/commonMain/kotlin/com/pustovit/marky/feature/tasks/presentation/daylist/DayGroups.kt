package com.pustovit.marky.feature.tasks.presentation.daylist

import com.pustovit.marky.feature.tasks.domain.CalendarDay
import com.pustovit.marky.feature.tasks.domain.DaySummary
import com.pustovit.marky.feature.tasks.domain.Weekday

internal data class GroupedDays(
    val today: List<DaySummary>,
    val upcoming: List<DaySummary>,
    val earlier: List<DaySummary>,
)

internal fun groupDays(days: List<DaySummary>, today: CalendarDay): GroupedDays {
    val todayIso = today.toIso()
    return GroupedDays(
        today = days.filter { it.date == todayIso },
        upcoming = days.filter { it.date > todayIso }.sortedBy { it.date },
        earlier = days.filter { it.date < todayIso }.sortedByDescending { it.date },
    )
}

sealed interface DayLabel {
    data object Today : DayLabel
    data object Tomorrow : DayLabel
    data object Yesterday : DayLabel
    data class NamedWeekday(val weekday: Weekday) : DayLabel
    data class Full(val day: CalendarDay) : DayLabel
}

internal fun dayLabel(date: String, today: CalendarDay): DayLabel {
    val parsed = CalendarDay.parseIso(date) ?: return DayLabel.Full(CalendarDay(1, 1, 1))
    return when (parsed.daysAfter(today)) {
        0L -> DayLabel.Today
        1L -> DayLabel.Tomorrow
        -1L -> DayLabel.Yesterday
        in -6L..-2L, in 2L..6L -> DayLabel.NamedWeekday(parsed.weekday())
        else -> DayLabel.Full(parsed)
    }
}
