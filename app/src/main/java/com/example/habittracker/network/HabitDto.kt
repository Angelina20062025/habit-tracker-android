package com.example.habittracker.network

data class HabitDto(
    val id: Long,
    val name: String,
    val description: String?,
    val categoryId: Long?,
    val categoryName: String?,
    val targetCount: Int,
    val frequency: String,
    val weekdays: List<Int>?,
    val isTemplate: Boolean
)