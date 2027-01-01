package com.example.dailyplanner.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object GoalConstants {
    val CATEGORIES = listOf(
        "Tugas Kampus",
        "Belajar Mandiri",
        "Lari",
        "Hiburan Pribadi"
    )
    val UNITS = listOf("task", "menit", "jam")
    val PERIODS = listOf("this_week", "next_week")
}

@Serializable
data class GoalTaskSummary(
    val id: Int,
    val title: String,
    val status: String = "Belum Selesai",
    @SerialName("scheduled_date")
    val scheduledDate: String? = null,
    @SerialName("start_time")
    val startTime: String? = null,
    @SerialName("end_time")
    val endTime: String? = null
)

@Serializable
data class WeeklyGoal(
    val id: Int,
    @SerialName("user_id")
    val userId: Int,
    val title: String,
    val category: String,
    @SerialName("target_value")
    val targetValue: String,
    @SerialName("current_value")
    val currentValue: String = "0",
    val unit: String,
    @SerialName("week_start_date")
    val weekStartDate: String,
    @SerialName("week_end_date")
    val weekEndDate: String,
    @SerialName("Tasks")
    val tasks: List<GoalTaskSummary> = emptyList()
)

@Serializable
data class CreateGoalRequest(
    val title: String,
    val category: String,
    @SerialName("target_value")
    val targetValue: Double,
    val unit: String? = null,
    val period: String? = null,
    @SerialName("week_start_date")
    val weekStartDate: String? = null
)

@Serializable
data class UpdateGoalRequest(
    val title: String? = null,
    val category: String? = null,
    @SerialName("target_value")
    val targetValue: Double? = null,
    @SerialName("current_value")
    val currentValue: Double? = null,
    val unit: String? = null,
    val period: String? = null,
    @SerialName("week_start_date")
    val weekStartDate: String? = null
)

data class GoalUiState(
    val goals: List<WeeklyGoal> = emptyList(),
    val goalDeadlines: Map<Int, String> = emptyMap(),
    val selectedCategory: String? = null,
    val selectedWeekStart: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)