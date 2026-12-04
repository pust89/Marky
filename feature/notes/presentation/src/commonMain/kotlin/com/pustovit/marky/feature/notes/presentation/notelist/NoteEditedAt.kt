package com.pustovit.marky.feature.notes.presentation.notelist

internal const val DAY_MILLIS = 86_400_000L
private const val HOUR_MILLIS = 3_600_000L
private const val MINUTE_MILLIS = 60_000L

internal fun editedAt(updatedAtEpochMillis: Long, nowEpochMillis: Long): EditedAt {
    val updatedDay = epochDay(updatedAtEpochMillis)
    val nowDay = epochDay(nowEpochMillis)
    val dayGap = nowDay - updatedDay
    if (dayGap < 0) return EditedAt.MinutesAgo(0)
    if (dayGap == 0L) {
        val elapsed = (nowEpochMillis - updatedAtEpochMillis).coerceAtLeast(0L)
        val hours = elapsed / HOUR_MILLIS
        if (hours >= 1L) return EditedAt.HoursAgo(hours.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        val minutes = elapsed / MINUTE_MILLIS
        return EditedAt.MinutesAgo(minutes.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
    }
    if (dayGap == 1L) return EditedAt.Yesterday
    if (dayGap in 2L..6L) return EditedAt.Weekday(noteWeekday(updatedDay))
    val date = civilDate(updatedDay)
    return EditedAt.FullDate(year = date.year, month = date.month, day = date.day)
}

internal fun epochDay(epochMillis: Long): Long {
    val quotient = epochMillis / DAY_MILLIS
    val remainder = epochMillis % DAY_MILLIS
    return if (remainder == 0L || epochMillis >= 0L) quotient else quotient - 1
}

internal fun noteWeekday(epochDay: Long): NoteWeekday {
    val index = floorMod(epochDay + 3, 7).toInt()
    return NoteWeekday.entries[index]
}

internal data class CivilDate(val year: Int, val month: Int, val day: Int)

internal fun civilDate(epochDay: Long): CivilDate {
    val z = epochDay + 719468
    val era = if (z >= 0) z / 146097 else (z - 146096) / 146097
    val doe = (z - era * 146097).toInt()
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    val y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val day = doy - (153 * mp + 2) / 5 + 1
    val month = mp + if (mp < 10) 3 else -9
    val year = (y + if (month <= 2) 1 else 0).toInt()
    return CivilDate(year = year, month = month, day = day)
}

private fun floorMod(value: Long, divisor: Long): Long {
    val remainder = value % divisor
    return if (remainder >= 0) remainder else remainder + divisor
}
