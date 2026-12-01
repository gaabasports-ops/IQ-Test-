package com.gaabasports.reasoningtest.domain

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CalendarMathTest {

    @Test
    fun `a week has seven days`() {
        assertEquals(7, CalendarMath.DAYS_PER_WEEK)
        assertEquals(7, WeekDay.entries.size)
    }

    @Test
    fun `positive offsets move forward`() {
        assertEquals(WeekDay.TUESDAY, CalendarMath.dayOfWeekAfter(WeekDay.MONDAY, 1))
        assertEquals(WeekDay.SUNDAY, CalendarMath.dayOfWeekAfter(WeekDay.MONDAY, 6))
    }

    @Test
    fun `offsets wrap around the week`() {
        assertEquals(WeekDay.MONDAY, CalendarMath.dayOfWeekAfter(WeekDay.MONDAY, 7))
        assertEquals(WeekDay.TUESDAY, CalendarMath.dayOfWeekAfter(WeekDay.MONDAY, 8))
        assertEquals(WeekDay.SUNDAY, CalendarMath.dayOfWeekAfter(WeekDay.MONDAY, 300))
    }

    @Test
    fun `negative offsets move backwards`() {
        assertEquals(WeekDay.SUNDAY, CalendarMath.dayOfWeekAfter(WeekDay.MONDAY, -1))
        assertEquals(WeekDay.THURSDAY, CalendarMath.dayOfWeekAfter(WeekDay.FRIDAY, -1))
    }

    @Test
    fun `forward and backward agree for every day and offset`() {
        WeekDay.entries.forEach { day ->
            (-400..400).forEach { offset ->
                val forward = CalendarMath.dayOfWeekAfter(day, offset)
                val backward = CalendarMath.dayOfWeekAfter(forward, -offset)
                assertEquals(day, backward, "Round trip failed for $day and $offset")
            }
        }
    }

    @Test
    fun `a large offset only depends on its remainder`() {
        WeekDay.entries.forEach { day ->
            assertEquals(
                CalendarMath.dayOfWeekAfter(day, 300 % 7),
                CalendarMath.dayOfWeekAfter(day, 300),
                "300 days is the same as ${300 % 7} days for $day",
            )
            assertEquals(
                CalendarMath.dayOfWeekAfter(day, 1000 % 7),
                CalendarMath.dayOfWeekAfter(day, 1000),
                "1000 days is the same as ${1000 % 7} days for $day",
            )
        }
    }

    @Test
    fun `floorMod never returns a negative result`() {
        assertEquals(0, CalendarMath.floorMod(0, 7))
        assertEquals(6, CalendarMath.floorMod(-1, 7))
        assertEquals(1, CalendarMath.floorMod(-6, 7))
        assertEquals(3, CalendarMath.floorMod(17, 7))
        assertEquals(4, CalendarMath.floorMod(-17, 7))
    }

    @Test
    fun `floorMod rejects a non-positive modulus`() {
        assertFailsWith<IllegalArgumentException> { CalendarMath.floorMod(1, 0) }
        assertFailsWith<IllegalArgumentException> { CalendarMath.floorMod(1, -7) }
    }

    @Test
    fun `WeekDay plus behaves like dayOfWeekAfter`() {
        assertEquals(
            CalendarMath.dayOfWeekAfter(WeekDay.WEDNESDAY, 100),
            WeekDay.WEDNESDAY.plus(100),
        )
        assertEquals(
            CalendarMath.dayOfWeekAfter(WeekDay.WEDNESDAY, -100),
            WeekDay.WEDNESDAY.plus(-100),
        )
    }

    @Test
    fun `every day exposes its own resource key`() {
        val keys = WeekDay.entries.map { it.key }
        assertEquals(7, keys.toSet().size)
        assertEquals("day_monday", WeekDay.MONDAY.key)
        assertEquals("day_sunday", WeekDay.SUNDAY.key)
    }
}
