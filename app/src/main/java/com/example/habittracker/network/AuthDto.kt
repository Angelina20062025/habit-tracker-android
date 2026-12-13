package com.example.habittracker.network

data class LoginRequest(
    val username: String,
    val password: String
)

data class JwtResponse(
    val token: String
)