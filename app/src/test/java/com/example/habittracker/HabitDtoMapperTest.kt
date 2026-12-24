package com.example.habittracker

import com.example.habittracker.network.HabitDto
import org.junit.Assert.assertEquals
import org.junit.Test

class HabitDtoMapperTest {

    private fun formatHabitInfo(habit: HabitDto): String {
        val freq = if (habit.frequency == "DAILY") "Ежедневно" else "Еженедельно"
        return "Цель: ${habit.targetCount} раз(а). $freq"
    }

    @Test
    fun formatHabitInfo_daily() {
        val habit = HabitDto(
            id = 1,
            name = "Бег",
            description = "Утром",
            categoryId = null,
            categoryName = null,
            targetCount = 1,
            frequency = "DAILY",
            weekdays = null,
            isTemplate = false
        )
        assertEquals("Цель: 1 раз(а). Ежедневно", formatHabitInfo(habit))
    }

    @Test
    fun formatHabitInfo_weekly() {
        val habit = HabitDto(
            id = 2,
            name = "Книга",
            description = null,
            categoryId = null,
            categoryName = null,
            targetCount = 3,
            frequency = "WEEKLY",
            weekdays = listOf(1, 3, 5),
            isTemplate = true
        )
        assertEquals("Цель: 3 раз(а). Еженедельно", formatHabitInfo(habit))
    }
}