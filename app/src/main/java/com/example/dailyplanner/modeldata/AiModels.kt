package com.example.dailyplanner.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecommendSlotsRequest(
    val title: String,
    val category: String,
    @SerialName("scheduled_date")
    val scheduledDate: String,
    @SerialName("duration_minutes")
    val durationMinutes: Int,
    val deadline: String? = null
)

@Serializable
data class RescheduleRequest(
    @SerialName("task_id")
    val taskId: Int,
    @SerialName("target_date")
    val targetDate: String? = null,
    val reason: String? = null
)

@Serializable
data class AiSlotOption(
    @SerialName("start_time")
    val startTime: String,
    @SerialName("end_time")
    val endTime: String,
    @SerialName("ai_reasoning")
    val aiReasoning: String = ""
)

@Serializable
data class FreeSlot(
    @SerialName("start_time")
    val startTime: String,
    @SerialName("end_time")
    val endTime: String,
    @SerialName("available_minutes")
    val availableMinutes: Int = 0
)

@Serializable
data class SearchedDateRange(
    val from: String,
    val to: String
)

@Serializable
data class RecommendSlotsData(
    @SerialName("scheduled_date")
    val scheduledDate: String,
    @SerialName("requested_date")
    val requestedDate: String,
    @SerialName("day_of_week")
    val dayOfWeek: String,
    @SerialName("duration_minutes")
    val durationMinutes: Int,
    @SerialName("used_fallback")
    val usedFallback: Boolean = false,
    @SerialName("searched_range")
    val searchedRange: SearchedDateRange? = null,
    val options: List<AiSlotOption> = emptyList(),
    @SerialName("free_slots")
    val freeSlots: List<FreeSlot> = emptyList()
)

@Serializable
data class RescheduleData(
    val task: Task,
    @SerialName("target_date")
    val targetDate: String,
    @SerialName("day_of_week")
    val dayOfWeek: String,
    @SerialName("duration_minutes")
    val durationMinutes: Int,
    @SerialName("used_fallback")
    val usedFallback: Boolean = false,
    val options: List<AiSlotOption> = emptyList(),
    @SerialName("free_slots")
    val freeSlots: List<FreeSlot> = emptyList()
)

data class AiUiState(
    val isLoading: Boolean = false,
    val recommendation: RecommendSlotsData? = null,
    val rescheduleResult: RescheduleData? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
