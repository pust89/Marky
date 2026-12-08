package com.pustovit.marky.feature.tasks.domain

data class CalendarDay(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<CalendarDay> {
    fun toIso(): String {
        return "${year.toString().padStart(4, '0')}-" +
            "${month.toString().padStart(2, '0')}-" +
            day.toString().padStart(2, '0')
    }

    fun plusDays(days: Int): CalendarDay = fromEpochDay(toEpochDay() + days)

    fun daysAfter(other: CalendarDay): Long = toEpochDay() - other.toEpochDay()

    fun weekday(): Weekday {
        val index = floorMod(toEpochDay() + 3, 7).toInt()
        return Weekday.entries[index]
    }

    override fun compareTo(other: CalendarDay): Int = toIso().compareTo(other.toIso())

    companion object {
        fun parseIso(value: String): CalendarDay? {
            val parts = value.split('-')
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val day = parts[2].toIntOrNull() ?: return null
            if (year !in 1..9999 || month !in 1..12 || day !in 1..31) return null
            val parsed = CalendarDay(year, month, day)
            val roundTrip = fromEpochDay(parsed.toEpochDay())
            return parsed.takeIf { it == roundTrip && it.toIso() == value }
        }
    }
}

enum class Weekday {
    Monday,
    Tuesday,
    Wednesday,
    Thursday,
    Friday,
    Saturday,
    Sunday,
}

fun interface LocalDates {
    fun today(): CalendarDay
}

internal fun CalendarDay.toEpochDay(): Long {
    var year = this.year.toLong()
    val month = this.month.toLong()
    val day = this.day.toLong()
    year -= if (month <= 2) 1 else 0
    val era = if (year >= 0) year / 400 else (year - 399) / 400
    val yearOfEra = year - era * 400
    val dayOfYear = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
    val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
    return era * 146097 + dayOfEra - 719468
}

internal fun fromEpochDay(epochDay: Long): CalendarDay {
    val shifted = epochDay + 719468
    val era = if (shifted >= 0) shifted / 146097 else (shifted - 146096) / 146097
    val dayOfEra = (shifted - era * 146097).toInt()
    val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36524 - dayOfEra / 146096) / 365
    val year = yearOfEra + era * 400
    val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
    val monthPart = (5 * dayOfYear + 2) / 153
    val day = dayOfYear - (153 * monthPart + 2) / 5 + 1
    val month = monthPart + if (monthPart < 10) 3 else -9
    val adjustedYear = (year + if (month <= 2) 1 else 0).toInt()
    return CalendarDay(year = adjustedYear, month = month, day = day)
}

private fun floorMod(value: Long, divisor: Long): Long {
    val remainder = value % divisor
    return if (remainder >= 0) remainder else remainder + divisor
}
