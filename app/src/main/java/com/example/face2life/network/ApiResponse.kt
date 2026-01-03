package com.example.face2life.network

data class ApiResponse(
    val status: String,
    val message: String,
    val username: String? = null
)
