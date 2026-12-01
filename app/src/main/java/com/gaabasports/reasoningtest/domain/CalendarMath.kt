package com.gaabasports.reasoningtest.domain

/**
 * Days of the week, ordered as [ordinal] so that modular arithmetic works:
 * `WeekDay.entries[floorMod(ordinal + days, 7)]`.
 *
 * [key] is the `strings.xml` entry holding the translated day name.
 */
enum class WeekDay(val key: String) {
    MONDAY("day_monday"),
    TUESDAY("day_tuesday"),
    WEDNESDAY("day_wednesday"),
    THURSDAY("day_thursday"),
    FRIDAY("day_friday"),
    SATURDAY("day_saturday"),
    SUNDAY("day_sunday"),
    ;

    /** The day that is [days] days after this one; [days] may be negative. */
    fun plus(days: Int): WeekDay = CalendarMath.dayOfWeekAfter(this, days)
}

/** Pure calendar arithmetic used by the day-of-week logic questions. */
object CalendarMath {

    const val DAYS_PER_WEEK: Int = 7

    /** Mathematical modulo that never returns a negative result. */
    fun floorMod(value: Int, modulus: Int): Int {
        require(modulus > 0) { "Modulus must be positive but was $modulus" }
        val remainder = value % modulus
        return if (remainder < 0) remainder + modulus else remainder
    }

    /**
     * The weekday that falls [offsetDays] after [start]. Positive offsets move into the future,
     * negative offsets into the past, and offsets larger than a week wrap around.
     */
    fun dayOfWeekAfter(start: WeekDay, offsetDays: Int): WeekDay {
        val index = floorMod(start.ordinal + offsetDays, DAYS_PER_WEEK)
        return WeekDay.entries[index]
    }
}
