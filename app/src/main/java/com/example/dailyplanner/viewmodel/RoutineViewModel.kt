package com.example.dailyplanner.viewmodel

import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dailyplanner.apiservice.RetrofitClient
import com.example.dailyplanner.modeldata.CreateRoutineRequest
import com.example.dailyplanner.modeldata.RoutineUiState
import com.example.dailyplanner.modeldata.UpdateRoutineRequest
import com.example.dailyplanner.repository.RoutineRepository
import com.example.dailyplanner.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoutineViewModel(
    private val repository: RoutineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoutineUiState())
    val uiState: StateFlow<RoutineUiState> = _uiState.asStateFlow()

    fun loadRoutines() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getRoutines(
                dayOfWeek = state.selectedDay,
                category = state.selectedCategory,
                search = state.searchQuery
            )
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, routines = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun selectDay(day: String) {
        if (_uiState.value.selectedDay == day) return
        _uiState.update { it.copy(selectedDay = day) }
        loadRoutines()
    }

    fun selectCategory(category: String?) {
        val next = if (_uiState.value.selectedCategory == category) null else category
        _uiState.update { it.copy(selectedCategory = next) }
        loadRoutines()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadRoutines()
    }

    fun createRoutine(
        title: String,
        category: String,
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        location: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = CreateRoutineRequest(
                title = title.trim(),
                category = category,
                dayOfWeek = dayOfWeek,
                startTime = startTime,
                endTime = endTime,
                location = location?.trim()?.takeIf { it.isNotEmpty() }
            )
            repository.createRoutine(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedDay = dayOfWeek,
                            successMessage = "Jadwal rutin berhasil ditambahkan."
                        )
                    }
                    loadRoutines()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun updateRoutine(
        id: Int,
        title: String,
        category: String,
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        location: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val request = UpdateRoutineRequest(
                title = title.trim(),
                category = category,
                dayOfWeek = dayOfWeek,
                startTime = startTime,
                endTime = endTime,
                location = location?.trim() ?: ""
            )
            repository.updateRoutine(id, request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedDay = dayOfWeek,
                            successMessage = "Jadwal rutin berhasil diperbarui."
                        )
                    }
                    loadRoutines()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteRoutine(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            repository.deleteRoutine(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, successMessage = msg) }
                    loadRoutines()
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
        _uiState.value = RoutineUiState()
    }
}

class RoutineViewModelFactory(
    private val repository: RoutineRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutineViewModel::class.java)) {
            return RoutineViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
