package com.pustovit.marky.feature.tasks.presentation.picker

import android.app.DatePickerDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.pustovit.marky.feature.tasks.domain.CalendarDay
import java.util.Calendar

@Composable
actual fun rememberDatePicker(
    minimum: CalendarDay,
    onDate: (CalendarDay) -> Unit,
): DatePickerLauncher {
    val context = LocalContext.current
    val onDateState = rememberUpdatedState(onDate)
    val minimumState = rememberUpdatedState(minimum)
    return remember {
        DatePickerLauncher {
            val min = minimumState.value
            val dialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    onDateState.value(CalendarDay(year, month + 1, day))
                },
                min.year,
                min.month - 1,
                min.day,
            )
            dialog.datePicker.minDate = min.startOfDayMillis()
            dialog.show()
        }
    }
}

private fun CalendarDay.startOfDayMillis(): Long {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.YEAR, year)
    calendar.set(Calendar.MONTH, month - 1)
    calendar.set(Calendar.DAY_OF_MONTH, day)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}
