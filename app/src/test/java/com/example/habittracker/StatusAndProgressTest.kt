package com.example.habittracker

import com.example.habittracker.network.ProgressDto
import org.junit.Assert.assertEquals
import org.junit.Test

class StatusAndProgressTest {

    private fun translateStatus(status: String): String = when (status) {
        "ACTIVE" -> "В процессе"
        "COMPLETED" -> "Освоена"
        "ABANDONED" -> "Брошена"
        else -> status
    }

    private fun formatPeriodProgress(progress: ProgressDto): String {
        val label = if (progress.frequency == "WEEKLY") "За неделю" else "Сегодня"
        return "$label: ${progress.currentPeriodCount} / ${progress.targetCount}"
    }

    private fun buildProgress(
        status: String = "ACTIVE",
        frequency: String = "DAILY",
        currentPeriodCount: Long = 0,
        targetCount: Int = 1
    ): ProgressDto = ProgressDto(
        id = 1L,
        habitId = 10L,
        habitName = "Пить воду",
        status = status,
        startDate = "2026-01-01",
        currentCountStreak = 0,
        maxCountStreak = 0,
        currentPeriodStreak = 0,
        maxPeriodStreak = 0,
        missedCount = 0,
        targetCount = targetCount,
        currentPeriodCount = currentPeriodCount,
        frequency = frequency
    )

    @Test
    fun translateStatus_shouldReturnRussianForActive() {
        assertEquals("В процессе", translateStatus("ACTIVE"))
    }

    @Test
    fun translateStatus_shouldReturnRussianForCompleted() {
        assertEquals("Освоена", translateStatus("COMPLETED"))
    }

    @Test
    fun translateStatus_shouldReturnRussianForAbandoned() {
        assertEquals("Брошена", translateStatus("ABANDONED"))
    }

    @Test
    fun translateStatus_shouldReturnOriginalForUnknown() {
        assertEquals("SOMETHING", translateStatus("SOMETHING"))
    }

    @Test
    fun formatPeriodProgress_daily_shouldUseToday() {
        val p = buildProgress(frequency = "DAILY", currentPeriodCount = 2, targetCount = 3)
        assertEquals("Сегодня: 2 / 3", formatPeriodProgress(p))
    }

    @Test
    fun formatPeriodProgress_weekly_shouldUseWeek() {
        val p = buildProgress(frequency = "WEEKLY", currentPeriodCount = 1, targetCount = 5)
        assertEquals("За неделю: 1 / 5", formatPeriodProgress(p))
    }
}