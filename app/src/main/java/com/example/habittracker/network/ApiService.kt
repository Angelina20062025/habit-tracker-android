package com.example.habittracker.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<JwtResponse>

    @GET("api/habits")
    suspend fun getHabits(): Response<List<HabitDto>>

    data class StartHabitRequest(val habitId: Long)

    @POST("api/progress/start")
    suspend fun startHabit(@Body request: StartHabitRequest): Response<Unit>

    @GET("api/progress")
    suspend fun getMyProgresses(): Response<List<ProgressDto>>

    @POST("api/completions")
    suspend fun addCompletion(@Body request: CreateCompletionRequest): Response<Unit>
}