package com.example.habittracker.network

data class CategoryDto(
    val id: Long,
    val name: String,
    val isSystem: Boolean
)

data class CreateCategoryRequest(
    val name: String
)