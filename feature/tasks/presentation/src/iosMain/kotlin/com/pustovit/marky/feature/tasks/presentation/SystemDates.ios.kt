package com.pustovit.marky.feature.tasks.presentation

import com.pustovit.marky.feature.tasks.domain.CalendarDay
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate

actual fun systemToday(): CalendarDay {
    val calendar = NSCalendar.currentCalendar
    val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay
    val parts = calendar.components(units, NSDate())
    return CalendarDay(
        year = parts.year.toInt(),
        month = parts.month.toInt(),
        day = parts.day.toInt(),
    )
}
