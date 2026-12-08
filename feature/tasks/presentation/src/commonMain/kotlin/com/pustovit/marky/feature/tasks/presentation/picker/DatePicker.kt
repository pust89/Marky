package com.pustovit.marky.feature.tasks.presentation.picker

import androidx.compose.runtime.Composable
import com.pustovit.marky.feature.tasks.domain.CalendarDay

fun interface DatePickerLauncher {
    fun launch()
}

@Composable
expect fun rememberDatePicker(
    minimum: CalendarDay,
    onDate: (CalendarDay) -> Unit,
): DatePickerLauncher
