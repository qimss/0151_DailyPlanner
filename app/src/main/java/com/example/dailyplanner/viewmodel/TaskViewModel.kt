package com.example.dailyplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.modeldata.CompleteTaskRequest
import com.example.dailyplanner.modeldata.CreateTaskRequest
import com.example.dailyplanner.modeldata.TaskUiState
import com.example.dailyplanner.modeldata.UpdateTaskRequest
import com.example.dailyplanner.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TaskViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TaskUiState(selectedDate = todayIsoDate())
    )
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    fun loadTimeline(date: String = _uiState.value.selectedDate) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedDate = date, isLoading = true, errorMessage = null) }
            repository.getTimeline(date)
                .onSuccess { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedDate = data.date,
                            dayOfWeek = data.dayOfWeek,
                            routines = data.routines,
                            tasks = data.tasks,
                            timelineItems = data.items
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadFilteredTasks() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getTasks(
                date = state.selectedDate,
                category = state.selectedCategory,
                status = state.selectedStatus,
                isAiRecommended = if (state.onlyAiRecommended) true else null,
                search = state.searchQuery
            )
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, tasks = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun selectDate(date: String) {
        if (_uiState.value.selectedDate == date) return
        _uiState.update { it.copy(selectedDate = date) }
        loadTimeline(date)
    }

    fun selectCategory(category: String?) {
        val next = if (_uiState.value.selectedCategory == category) null else category
        _uiState.update { it.copy(selectedCategory = next) }
        refreshByActiveFilter()
    }

    fun selectStatus(status: String?) {
        val next = if (_uiState.value.selectedStatus == status) null else status
        _uiState.update { it.copy(selectedStatus = next) }
        refreshByActiveFilter()
    }

    fun toggleAiFilter() {
        _uiState.update { it.copy(onlyAiRecommended = !it.onlyAiRecommended) }
        refreshByActiveFilter()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refreshByActiveFilter()
    }

    fun createTask(
        title: String,
        category: String,
        subType: String?,
        goalId: Int?,
        scheduledDate: String,
        startTime: String,
        endTime: String,
        deadline: String?,
        isAiRecommended: Boolean = false,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = CreateTaskRequest(
                title = title.trim(),
                category = category,
                subType = subType?.trim()?.takeIf { it.isNotEmpty() },
                goalId = goalId,
                scheduledDate = scheduledDate,
                startTime = startTime,
                endTime = endTime,
                deadline = deadline?.trim()?.takeIf { it.isNotEmpty() },
                isAiRecommended = isAiRecommended
            )
            repository.createTask(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedDate = scheduledDate,
                            successMessage = "Aktivitas Berhasil Ditambahkan"
                        )
                    }
                    loadTimeline(scheduledDate)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun updateTask(
        id: Int,
        title: String,
        category: String,
        subType: String?,
        goalId: Int?,
        scheduledDate: String,
        startTime: String,
        endTime: String,
        deadline: String?,
        status: String?,
        isAiRecommended: Boolean? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = UpdateTaskRequest(
                title = title.trim(),
                category = category,
                subType = subType?.trim() ?: "",
                goalId = goalId,
                scheduledDate = scheduledDate,
                startTime = startTime,
                endTime = endTime,
                deadline = deadline?.trim()?.takeIf { it.isNotEmpty() },
                status = status,
                isAiRecommended = isAiRecommended
            )
            repository.updateTask(id, request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedDate = scheduledDate,
                            successMessage = "Aktivitas Berhasil Diperbarui"
                        )
                    }
                    loadTimeline(scheduledDate)
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun completeTask(
        id: Int,
        status: String?,
        isSubmitted: Boolean?,
        runDistanceKm: Double?,
        runPace: Double?,
        overtimeMinutes: Int?,
        actualEndTime: String?,
        proofPhotoPath: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = CompleteTaskRequest(
                status = status,
                isSubmitted = isSubmitted,
                runDistanceKm = runDistanceKm,
                runPace = runPace,
                overtimeMinutes = overtimeMinutes,
                actualEndTime = actualEndTime?.trim()?.takeIf { it.isNotEmpty() },
                proofPhotoPath = proofPhotoPath?.trim()?.takeIf { it.isNotEmpty() }
            )
            repository.completeTask(id, request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successMessage = "Status aktivitas berhasil diperbarui."
                        )
                    }
                    loadTimeline()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.deleteTask(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = msg) }
                    loadTimeline()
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
        _uiState.value = TaskUiState(selectedDate = todayIsoDate())
    }

    private fun refreshByActiveFilter() {
        val s = _uiState.value
        val hasFilter = s.selectedCategory != null ||
                s.selectedStatus != null ||
                s.onlyAiRecommended ||
                s.searchQuery.isNotBlank()
        if (hasFilter) loadFilteredTasks() else loadTimeline()
    }

    private fun todayIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}

class TaskViewModelFactory(
    private val repository: TaskRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}