package com.example.habittracker.network

data class ProgressDto(
    val id: Long,
    val habitId: Long,
    val habitName: String,
    val status: String,
    val startDate: String,
    val currentCountStreak: Int,
    val maxCountStreak: Int,
    val currentPeriodStreak: Int,
    val maxPeriodStreak: Int,
    val missedCount: Int
)

data class CreateCompletionRequest(
    val progressId: Long,
    val note: String?
)