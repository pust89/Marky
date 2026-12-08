package com.pustovit.marky.feature.tasks.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalendarDayTest {
    @Test
    fun `iso dates round trip across month and leap day boundaries`() {
        listOf(
            CalendarDay(2026, 12, 8),
            CalendarDay(2026, 12, 31),
            CalendarDay(2027, 1, 1),
            CalendarDay(2024, 2, 28),
            CalendarDay(2024, 2, 29),
            CalendarDay(2024, 3, 1),
            CalendarDay(2023, 2, 28),
            CalendarDay(2023, 3, 1),
        ).forEach { day ->
            assertEquals(day, CalendarDay.parseIso(day.toIso()), day.toIso())
        }
    }

    @Test
    fun `plus one day crosses the year and rejects a date that is not real`() {
        assertEquals(CalendarDay(2027, 1, 1), CalendarDay(2026, 12, 31).plusDays(1))
        assertEquals(CalendarDay(2024, 2, 29), CalendarDay(2024, 2, 28).plusDays(1))
        assertEquals(CalendarDay(2024, 3, 1), CalendarDay(2024, 2, 29).plusDays(1))
        assertEquals(CalendarDay(2023, 3, 1), CalendarDay(2023, 2, 28).plusDays(1))
        assertNull(CalendarDay.parseIso("2023-02-29"))
        assertNull(CalendarDay.parseIso("2026-13-01"))
        assertNull(CalendarDay.parseIso("08-12-2026"))
    }

    @Test
    fun `8 December 2026 is a Tuesday`() {
        assertEquals(Weekday.Tuesday, CalendarDay(2026, 12, 8).weekday())
        assertEquals(Weekday.Wednesday, CalendarDay(2026, 12, 9).weekday())
        assertEquals(Weekday.Monday, CalendarDay(2026, 12, 7).weekday())
    }
}
