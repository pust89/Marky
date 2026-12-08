package com.pustovit.marky.feature.tasks.presentation

import com.pustovit.marky.feature.tasks.domain.CalendarDay
import com.pustovit.marky.feature.tasks.domain.LocalDates

expect fun systemToday(): CalendarDay

class SystemLocalDates : LocalDates {
    override fun today(): CalendarDay = systemToday()
}
