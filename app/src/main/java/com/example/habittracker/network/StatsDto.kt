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

data class OverallStatsDto(
    val totalHabits: Long,
    val activeCount: Long,
    val completedCount: Long,
    val abandonedCount: Long,
    val totalCompletions: Long,
    val maxCountStreak: Int,
    val maxCountStreakHabitName: String,
    val maxPeriodStreak: Int,
    val maxPeriodStreakHabitName: String
)

data class DailyStat(
    val date: String,
    val completedCount: Long,
    val isGoalReached: Boolean
)