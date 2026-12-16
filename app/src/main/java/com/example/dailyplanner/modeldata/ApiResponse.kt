package com.example.dailyplanner.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class CheckEmailResponse(
    val success: Boolean,
    val available: Boolean,
    val message: String? = null
)