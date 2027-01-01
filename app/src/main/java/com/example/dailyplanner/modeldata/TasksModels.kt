package com.example.dailyplanner.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object TaskConstants {
    val CATEGORIES = listOf(
        "Tugas Kampus",
        "Belajar Mandiri",
        "Lari",
        "Hiburan Pribadi"
    )
    val STATUSES = listOf(
        "Belum Selesai",
        "Selesai",
        "Terlambat",
        "Tidak Mengumpulkan"
    )
    val COMPLETE_STATUSES = listOf(
        "Selesai",
        "Terlambat",
        "Tidak Mengumpulkan"
    )
}

@Serializable
data class Task(
    val id: Int,
    @SerialName("user_id")
    val userId: Int,
    @SerialName("goal_id")
    val goalId: Int? = null,
    val title: String,
    val category: String,
    @SerialName("sub_type")
    val subType: String? = null,
    @SerialName("scheduled_date")
    val scheduledDate: String? = null,
    @SerialName("start_time")
    val startTime: String? = null,
    @SerialName("end_time")
    val endTime: String? = null,
    val deadline: String? = null,
    val status: String = "Belum Selesai",
    @SerialName("is_submitted")
    val isSubmitted: Boolean? = null,
    @SerialName("run_distance_km")
    val runDistanceKm: String? = null,
    @SerialName("run_pace")
    val runPace: String? = null,
    @SerialName("run_duration_minutes")
    val runDurationMinutes: String? = null,
    @SerialName("overtime_minutes")
    val overtimeMinutes: Int? = null,
    @SerialName("proof_photo_path")
    val proofPhotoPath: String? = null,
    @SerialName("is_ai_recommended")
    val isAiRecommended: Boolean = false
)

@Serializable
data class CreateTaskRequest(
    val title: String,
    val category: String,
    @SerialName("sub_type")
    val subType: String? = null,
    @SerialName("goal_id")
    val goalId: Int? = null,
    @SerialName("scheduled_date")
    val scheduledDate: String? = null,
    @SerialName("start_time")
    val startTime: String? = null,
    @SerialName("end_time")
    val endTime: String? = null,
    val deadline: String? = null,
    @SerialName("is_ai_recommended")
    val isAiRecommended: Boolean? = null
)

@Serializable
data class UpdateTaskRequest(
    val title: String? = null,
    val category: String? = null,
    @SerialName("sub_type")
    val subType: String? = null,
    @SerialName("goal_id")
    val goalId: Int? = null,
    @SerialName("scheduled_date")
    val scheduledDate: String? = null,
    @SerialName("start_time")
    val startTime: String? = null,
    @SerialName("end_time")
    val endTime: String? = null,
    val deadline: String? = null,
    val status: String? = null,
    @SerialName("is_ai_recommended")
    val isAiRecommended: Boolean? = null
)

@Serializable
data class CompleteTaskRequest(
    val status: String? = null,
    @SerialName("is_submitted")
    val isSubmitted: Boolean? = null,
    @SerialName("run_distance_km")
    val runDistanceKm: Double? = null,
    @SerialName("run_pace")
    val runPace: Double? = null,
    @SerialName("overtime_minutes")
    val overtimeMinutes: Int? = null,
    @SerialName("actual_end_time")
    val actualEndTime: String? = null,
    @SerialName("proof_photo_path")
    val proofPhotoPath: String? = null
)

@Serializable
data class TimelineItem(
    @SerialName("item_type")
    val itemType: String,
    val id: Int,
    val title: String,
    val category: String,
    @SerialName("start_time")
    val startTime: String,
    @SerialName("end_time")
    val endTime: String,
    @SerialName("day_of_week")
    val dayOfWeek: String? = null,
    val location: String? = null,
    @SerialName("goal_id")
    val goalId: Int? = null,
    @SerialName("sub_type")
    val subType: String? = null,
    @SerialName("scheduled_date")
    val scheduledDate: String? = null,
    val deadline: String? = null,
    val status: String? = null,
    @SerialName("is_ai_recommended")
    val isAiRecommended: Boolean? = null
)

@Serializable
data class TimelineData(
    val date: String,
    @SerialName("day_of_week")
    val dayOfWeek: String,
    val routines: List<Routine> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val items: List<TimelineItem> = emptyList()
)

data class TaskUiState(
    val selectedDate: String = "",
    val dayOfWeek: String = "",
    val routines: List<Routine> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val timelineItems: List<TimelineItem> = emptyList(),
    val selectedCategory: String? = null,
    val selectedStatus: String? = null,
    val onlyAiRecommended: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)