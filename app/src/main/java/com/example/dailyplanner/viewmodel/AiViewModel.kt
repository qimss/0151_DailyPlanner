package com.example.dailyplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.modeldata.AiUiState
import com.example.dailyplanner.modeldata.RecommendSlotsRequest
import com.example.dailyplanner.modeldata.RescheduleRequest
import com.example.dailyplanner.repository.AiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AiViewModel(
    private val repository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun recommendSlots(
        title: String,
        category: String,
        scheduledDate: String,
        durationMinutes: Int,
        deadline: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    recommendation = null,
                    errorMessage = null,
                    successMessage = null
                )
            }
            val request = RecommendSlotsRequest(
                title = title.trim(),
                category = category,
                scheduledDate = scheduledDate,
                durationMinutes = durationMinutes,
                deadline = deadline?.trim()?.takeIf { it.isNotEmpty() }
            )
            repository.recommendSlots(request)
                .onSuccess { data ->
                    _uiState.update { it.copy(isLoading = false, recommendation = data) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun rescheduleTask(
        taskId: Int,
        targetDate: String? = null,
        reason: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    rescheduleResult = null,
                    errorMessage = null,
                    successMessage = null
                )
            }
            val request = RescheduleRequest(
                taskId = taskId,
                targetDate = targetDate?.trim()?.takeIf { it.isNotEmpty() },
                reason = reason?.trim()?.takeIf { it.isNotEmpty() }
            )
            repository.rescheduleTask(request)
                .onSuccess { data ->
                    _uiState.update { it.copy(isLoading = false, rescheduleResult = data) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteAiTask(id: Int, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.deleteAiTask(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearRecommendation() {
        _uiState.update { it.copy(recommendation = null, errorMessage = null) }
    }

    fun clearReschedule() {
        _uiState.update { it.copy(rescheduleResult = null, errorMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun resetState() {
        _uiState.value = AiUiState()
    }
}

class AiViewModelFactory(
    private val repository: AiRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AiViewModel::class.java)) {
            return AiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
