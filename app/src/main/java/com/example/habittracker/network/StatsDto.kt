package com.example.habittracker.network

data class ProgressStatsDto(
    val progressId: Long,
    val habitName: String,
    val frequency: String,
    val targetCount: Int,
    val currentCountStreak: Int,
    val maxCountStreak: Int,
    val currentPeriodStreak: Int,
    val maxPeriodStreak: Int,
    val missedCount: Int,
    val totalCompletions: Int,
    val dailyStats: List<DailyStat>
)

data class DailyStat(
    val date: String,
    val completedCount: Long,
    val isGoalReached: Boolean
)