package com.example.habittracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ReminderTimeParserTest {

    private fun parseTime(timeStr: String): Pair<Int, Int> {
        val parts = timeStr.split(":")
        require(parts.size == 2) { "Неверный формат времени" }
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        require(hour in 0..23) { "Час вне диапазона" }
        require(minute in 0..59) { "Минуты вне диапазона" }
        return hour to minute
    }

    @Test
    fun parseTime_valid_09_30() {
        assertEquals(9 to 30, parseTime("09:30"))
    }

    @Test
    fun parseTime_valid_00_00() {
        assertEquals(0 to 0, parseTime("00:00"))
    }

    @Test
    fun parseTime_valid_23_59() {
        assertEquals(23 to 59, parseTime("23:59"))
    }

    @Test
    fun parseTime_invalidFormat_shouldThrow() {
        assertThrows(IllegalArgumentException::class.java) { parseTime("930") }
    }

    @Test
    fun parseTime_hourOutOfRange_shouldThrow() {
        assertThrows(IllegalArgumentException::class.java) { parseTime("25:00") }
    }

    @Test
    fun parseTime_minuteOutOfRange_shouldThrow() {
        assertThrows(IllegalArgumentException::class.java) { parseTime("12:75") }
    }
}