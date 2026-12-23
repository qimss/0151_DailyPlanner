package com.example.dailyplanner.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object RoutineConstants {
    val CATEGORIES = listOf("Kuliah", "Praktikum", "Lainnya")
    val DAYS = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
}

@Serializable
data class Routine(
    val id: Int,
    @SerialName("user_id")
    val userId: Int,
    val title: String,
    val category: String,
    @SerialName("day_of_week")
    val dayOfWeek: String,
    @SerialName("start_time")
    val startTime: String,
    @SerialName("end_time")
    val endTime: String,
    val location: String? = null
)

@Serializable
data class CreateRoutineRequest(
    val title: String,
    val category: String,
    @SerialName("day_of_week")
    val dayOfWeek: String,
    @SerialName("start_time")
    val startTime: String,
    @SerialName("end_time")
    val endTime: String,
    val location: String? = null
)

@Serializable
data class UpdateRoutineRequest(
    val title: String? = null,
    val category: String? = null,
    @SerialName("day_of_week")
    val dayOfWeek: String? = null,
    @SerialName("start_time")
    val startTime: String? = null,
    @SerialName("end_time")
    val endTime: String? = null,
    val location: String? = null
)

data class RoutineUiState(
    val routines: List<Routine> = emptyList(),
    val selectedDay: String = "Senin",
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
