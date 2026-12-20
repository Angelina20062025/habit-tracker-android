package com.example.habittracker.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.PATCH
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Streaming

interface ApiService {
    @GET("api/progress/{id}/stats")
    suspend fun getProgressStats(
        @Path("id") progressId: Long,
        @Query("days") days: Int = 30
    ): Response<ProgressStatsDto>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<JwtResponse>

    @GET("api/habits")
    suspend fun getHabits(
        @Query("frequency") frequency: String? = null,
        @Query("categoryId") categoryId: Long? = null
    ): Response<List<HabitDto>>

    data class StartHabitRequest(val habitId: Long)

    @POST("api/progress/start")
    suspend fun startHabit(@Body request: StartHabitRequest): Response<Unit>

    @GET("api/categories")
    suspend fun getCategories(): Response<List<CategoryDto>>

    @POST("api/categories")
    suspend fun createCategory(@Body request: CreateCategoryRequest): Response<CategoryDto>
    @GET("api/progress")
    suspend fun getMyProgresses(
        @Query("frequency") frequency: String? = null,
        @Query("categoryId") categoryId: Long? = null,
        @Query("completionFilter") completionFilter: String? = null
    ): Response<List<ProgressDto>>

    @POST("api/completions")
    suspend fun addCompletion(@Body request: CreateCompletionRequest): Response<Unit>

    @GET("api/progress/overall")
    suspend fun getOverallStats(): Response<OverallStatsDto>

    data class CreateHabitRequest(
        val name: String,
        val description: String?,
        val targetCount: Int,
        val frequency: String,
        val categoryId: Long?
    )

    @POST("api/habits")
    suspend fun createHabit(@Body request: CreateHabitRequest): Response<HabitDto>

    data class UserProfileDto(
        val username: String,
        val email: String,
        val firstName: String,
        val lastName: String,
        val role: String
    )

    data class UpdateProfileRequest(
        val firstName: String,
        val lastName: String?,
        val email: String
    )

    @PUT("api/auth/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserProfileDto>

    @Streaming
    @GET("api/progress/report")
    suspend fun downloadReport(): Response<okhttp3.ResponseBody>

    @PATCH("api/progress/{id}/status")
    suspend fun updateProgressStatus(
        @Path("id") progressId: Long,
        @Body request: UpdateProgressStatusRequest
    ): Response<ProgressDto>

    data class UpdateReminderRequest(
        val reminderEnabled: Boolean,
        val reminderTime: String
    )

    data class RegisterRequest(
        val username: String,
        val email: String,
        val password: String,
        val firstName: String,
        val lastName: String
    )

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<Unit>

    @PATCH("api/progress/{id}/reminder")
    suspend fun updateReminder(
        @Path("id") progressId: Long,
        @Body request: UpdateReminderRequest
    ): Response<Unit>

    @GET("api/auth/me")
    suspend fun getMyProfile(): Response<UserProfileDto>
}