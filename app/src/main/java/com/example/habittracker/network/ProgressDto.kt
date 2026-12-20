package com.example.habittracker.network

data class ProgressDto(
    val id: Long,
    val habitId: Long,
    val habitName: String,
    val frequency: String? = null,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val status: String,
    val startDate: String,
    val currentCountStreak: Int,
    val maxCountStreak: Int,
    val currentPeriodStreak: Int,
    val maxPeriodStreak: Int,
    val missedCount: Int,
    val targetCount: Int,
    val currentPeriodCount: Long
)

data class CreateCompletionRequest(
    val progressId: Long,
    val note: String?
)

data class UpdateProgressStatusRequest(
    val status: String
)