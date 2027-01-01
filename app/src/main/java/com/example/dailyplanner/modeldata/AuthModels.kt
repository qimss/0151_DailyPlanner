package com.example.dailyplanner.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int,
    val nickname: String,
    val email: String,
    @SerialName("wake_time")
    val wakeTime: String,
    @SerialName("sleep_time")
    val sleepTime: String,
    @SerialName("productive_start")
    val productiveStart: String,
    @SerialName("productive_end")
    val productiveEnd: String,
    val createdAt: String? = null
)

@Serializable
data class AuthData(
    val user: User,
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class TokenData(
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class RegisterRequest(
    val nickname: String,
    val email: String,
    val password: String,
    @SerialName("wake_time")
    val wakeTime: String? = null,
    @SerialName("sleep_time")
    val sleepTime: String? = null,
    @SerialName("productive_start")
    val productiveStart: String? = null,
    @SerialName("productive_end")
    val productiveEnd: String? = null
)

@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class LogoutRequest(
    val refreshToken: String
)

@Serializable
data class UpdateProfileRequest(
    val nickname: String? = null,
    @SerialName("wake_time")
    val wakeTime: String? = null,
    @SerialName("sleep_time")
    val sleepTime: String? = null,
    @SerialName("productive_start")
    val productiveStart: String? = null,
    @SerialName("productive_end")
    val productiveEnd: String? = null,
    @SerialName("current_password")
    val currentPassword: String? = null,
    @SerialName("new_password")
    val newPassword: String? = null,
    val refreshToken: String? = null
)

@Serializable
data class DeleteAccountRequest(
    val password: String,
    val refreshToken: String
)

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val user: User? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isEmailAvailable: Boolean? = null
)