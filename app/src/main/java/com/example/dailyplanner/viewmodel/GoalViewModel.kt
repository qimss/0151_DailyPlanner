package com.example.dailyplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.local.GoalDeadlineStore
import com.example.dailyplanner.modeldata.CreateGoalRequest
import com.example.dailyplanner.modeldata.GoalUiState
import com.example.dailyplanner.modeldata.UpdateGoalRequest
import com.example.dailyplanner.repository.GoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class GoalViewModel(
    private val repository: GoalRepository,
    private val deadlineStore: GoalDeadlineStore? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GoalUiState(
            selectedWeekStart = currentWeekMondayIso(),
            goalDeadlines = deadlineStore?.getAllDeadlines() ?: emptyMap()
        )
    )
    val uiState: StateFlow<GoalUiState> = _uiState.asStateFlow()

    fun loadGoals() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    goalDeadlines = deadlineStore?.getAllDeadlines() ?: it.goalDeadlines
                )
            }
            repository.getGoals(
                weekStart = state.selectedWeekStart,
                category = state.selectedCategory,
                search = state.searchQuery
            )
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, goals = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadGoalsForDate(isoDate: String) {
        val weekStart = weekMondayIsoFor(isoDate)
        viewModelScope.launch {
            _uiState.update {
                it.copy(goalDeadlines = deadlineStore?.getAllDeadlines() ?: it.goalDeadlines)
            }
            repository.getGoals(weekStart = weekStart)
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            selectedWeekStart = weekStart,
                            goals = list
                        )
                    }
                }
        }
    }

    fun selectCategory(category: String?) {
        val next = if (_uiState.value.selectedCategory == category) null else category
        _uiState.update { it.copy(selectedCategory = next) }
        loadGoals()
    }

    fun selectWeekStart(weekStart: String?) {
        if (_uiState.value.selectedWeekStart == weekStart) return
        _uiState.update { it.copy(selectedWeekStart = weekStart) }
        loadGoals()
    }

    fun shiftWeek(deltaWeeks: Int) {
        val current = _uiState.value.selectedWeekStart ?: currentWeekMondayIso()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        cal.time = sdf.parse(current) ?: return
        cal.add(Calendar.DAY_OF_MONTH, deltaWeeks * 7)
        val next = sdf.format(cal.time)
        _uiState.update { it.copy(selectedWeekStart = next) }
        loadGoals()
    }

    private fun currentWeekMondayIso(): String {
        return weekMondayIsoFor(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
        )
    }

    fun weekMondayIsoFor(isoDate: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = sdf.parse(isoDate) ?: return isoDate
            val cal = Calendar.getInstance().apply {
                firstDayOfWeek = Calendar.MONDAY
                time = parsed
            }
            val day = cal.get(Calendar.DAY_OF_WEEK)
            val diffToMonday = if (day == Calendar.SUNDAY) -6 else Calendar.MONDAY - day
            cal.add(Calendar.DAY_OF_MONTH, diffToMonday)
            sdf.format(cal.time)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadGoals()
    }

    fun createGoal(
        title: String,
        category: String,
        targetValue: Double,
        unit: String?,
        period: String? = "this_week",
        weekStartDate: String? = null,
        deadlineDate: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = CreateGoalRequest(
                title = title.trim(),
                category = category,
                targetValue = targetValue,
                unit = unit,
                period = period,
                weekStartDate = weekStartDate?.takeIf { it.isNotBlank() }
            )
            repository.createGoal(request)
                .onSuccess { created ->
                    if (!deadlineDate.isNullOrBlank()) {
                        deadlineStore?.saveDeadline(created.id, deadlineDate)
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            goalDeadlines = deadlineStore?.getAllDeadlines() ?: it.goalDeadlines,
                            successMessage = "Target Mingguan Berhasil Dibuat"
                        )
                    }
                    loadGoals()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun updateGoal(
        id: Int,
        title: String?,
        category: String?,
        targetValue: Double?,
        currentValue: Double?,
        unit: String?,
        period: String? = null,
        weekStartDate: String? = null,
        deadlineDate: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = UpdateGoalRequest(
                title = title?.trim(),
                category = category,
                targetValue = targetValue,
                currentValue = currentValue,
                unit = unit,
                period = period,
                weekStartDate = weekStartDate?.takeIf { it.isNotBlank() }
            )
            repository.updateGoal(id, request)
                .onSuccess {
                    if (deadlineDate != null) {
                        if (deadlineDate.isBlank()) {
                            deadlineStore?.removeDeadline(id)
                        } else {
                            deadlineStore?.saveDeadline(id, deadlineDate)
                        }
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            goalDeadlines = deadlineStore?.getAllDeadlines() ?: it.goalDeadlines,
                            successMessage = "Target Berhasil Diperbarui"
                        )
                    }
                    loadGoals()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteGoal(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.deleteGoal(id)
                .onSuccess { msg ->
                    deadlineStore?.removeDeadline(id)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            goalDeadlines = deadlineStore?.getAllDeadlines() ?: it.goalDeadlines,
                            successMessage = msg
                        )
                    }
                    loadGoals()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun resetState() {
        _uiState.value = GoalUiState(
            selectedWeekStart = currentWeekMondayIso(),
            goalDeadlines = deadlineStore?.getAllDeadlines() ?: emptyMap()
        )
    }
}

class GoalViewModelFactory(
    private val repository: GoalRepository,
    private val deadlineStore: GoalDeadlineStore? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GoalViewModel::class.java)) {
            return GoalViewModel(repository, deadlineStore) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}