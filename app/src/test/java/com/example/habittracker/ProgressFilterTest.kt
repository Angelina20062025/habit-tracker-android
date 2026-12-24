package com.example.habittracker

import com.example.habittracker.network.ProgressDto
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressFilterTest {

    private fun isDone(p: ProgressDto): Boolean =
        p.currentPeriodCount >= p.targetCount

    private fun filterByCompletion(list: List<ProgressDto>, wantDone: Boolean): List<ProgressDto> =
        list.filter { isDone(it) == wantDone }

    private fun p(
        id: Long,
        frequency: String,
        current: Long,
        target: Int
    ) = ProgressDto(
        id = id,
        habitId = id * 10,
        habitName = "Привычка $id",
        status = "ACTIVE",
        startDate = "2026-01-01",
        currentCountStreak = 0,
        maxCountStreak = 0,
        currentPeriodStreak = 0,
        maxPeriodStreak = 0,
        missedCount = 0,
        targetCount = target,
        currentPeriodCount = current,
        frequency = frequency
    )

    @Test
    fun daily_done_whenTodayCountReachedTarget() {
        val list = listOf(
            p(1, "DAILY", 3, 3),
            p(2, "DAILY", 2, 3),
            p(3, "DAILY", 1, 1)
        )

        val done = filterByCompletion(list, true)
        val notDone = filterByCompletion(list, false)

        assertEquals(listOf(1L, 3L), done.map { it.id })
        assertEquals(listOf(2L), notDone.map { it.id })
    }

    @Test
    fun weekly_notDone_whenWeekGoalNotReached() {
        val list = listOf(
            p(1, "WEEKLY", 3, 3),
            p(2, "WEEKLY", 2, 3),
            p(3, "WEEKLY", 0, 3)
        )

        val done = filterByCompletion(list, true)
        val notDone = filterByCompletion(list, false)

        assertEquals(listOf(1L), done.map { it.id })
        assertEquals(listOf(2L, 3L), notDone.map { it.id })
    }

    @Test
    fun weekly_done_atExactTarget_disappearsFromNotDone() {
        val list = listOf(p(1, "WEEKLY", 3, 3))
        val notDone = filterByCompletion(list, false)
        assertEquals(0, notDone.size)
    }
}