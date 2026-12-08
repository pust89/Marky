package com.pustovit.marky.feature.tasks.presentation

import com.pustovit.marky.feature.tasks.domain.CalendarDay
import java.util.Calendar

actual fun systemToday(): CalendarDay {
    val calendar = Calendar.getInstance()
    return CalendarDay(
        year = calendar.get(Calendar.YEAR),
        month = calendar.get(Calendar.MONTH) + 1,
        day = calendar.get(Calendar.DAY_OF_MONTH),
    )
}
