package com.example.dailyplanner.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeeklyEvaluation(
    val id: Int,
    @SerialName("user_id")
    val userId: Int,
    @SerialName("week_start_date")
    val weekStartDate: String,
    @SerialName("week_end_date")
    val weekEndDate: String,
    @SerialName("completion_rate")
    val completionRate: String = "0",
    @SerialName("score_tugas")
    val scoreTugas: String = "0",
    @SerialName("score_belajar")
    val scoreBelajar: String = "0",
    @SerialName("score_lari")
    val scoreLari: String = "0",
    @SerialName("score_hiburan")
    val scoreHiburan: String = "0",
    @SerialName("total_score")
    val totalScore: String = "0"
)

@Serializable
data class MonthlyEvaluation(
    val id: Int,
    @SerialName("user_id")
    val userId: Int,
    val month: Int,
    val year: Int,
    @SerialName("completion_rate")
    val completionRate: String = "0",
    @SerialName("score_tugas")
    val scoreTugas: String = "0",
    @SerialName("score_belajar")
    val scoreBelajar: String = "0",
    @SerialName("score_lari")
    val scoreLari: String = "0",
    @SerialName("score_hiburan")
    val scoreHiburan: String = "0",
    @SerialName("total_score")
    val totalScore: String = "0",
    @SerialName("trend_status")
    val trendStatus: String = "STABLE",
    @SerialName("ai_feedback")
    val aiFeedback: String = ""
)

@Serializable
data class ActivitySummary(
    val total: Int = 0,
    val completed: Int = 0,
    val late: Int = 0,
    val unsubmitted: Int = 0,
    val pending: Int = 0,
    val runMinutes: Double = 0.0,
    val overtimeMinutes: Int = 0
)

@Serializable
data class CurrentMonthlyEvaluationData(
    val eligible: Boolean = false,
    @SerialName("from_cache")
    val fromCache: Boolean = false,
    @SerialName("used_fallback")
    val usedFallback: Boolean = false,
    val month: Int,
    val year: Int,
    val evaluation: MonthlyEvaluation? = null,
    @SerialName("weekly_evaluations")
    val weeklyEvaluations: List<WeeklyEvaluation> = emptyList(),
    @SerialName("history_3_months")
    val history3Months: List<MonthlyEvaluation> = emptyList(),
    @SerialName("activity_summary")
    val activitySummary: ActivitySummary = ActivitySummary(),
    val activities: List<Task> = emptyList()
)

data class EvaluationUiState(
    val selectedMonth: Int = 1,
    val selectedYear: Int = 2027,
    val selectedTab: Int = 0,
    val weeklyEvaluations: List<WeeklyEvaluation> = emptyList(),
    val currentMonthly: CurrentMonthlyEvaluationData? = null,
    val monthlyArchive: List<MonthlyEvaluation> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isCalculating: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)