package com.example.dailyplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.modeldata.EvaluationUiState
import com.example.dailyplanner.repository.EvaluationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EvaluationViewModel(
    private val repository: EvaluationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        lastCompletedMonth().let { (m, y) ->
            EvaluationUiState(
                selectedMonth = m,
                selectedYear = y
            )
        }
    )
    val uiState: StateFlow<EvaluationUiState> = _uiState.asStateFlow()

    fun selectTab(index: Int) {
        val state = _uiState.value
        var nextMonth = state.selectedMonth
        var nextYear = state.selectedYear

        // Saat pindah ke tab Bulanan AI, tahan maksimal bulan lalu (bulan berjalan belum selesai)
        if (index == 0) {
            val (maxMonth, maxYear) = lastCompletedMonth()
            if (isAfter(nextYear, nextMonth, maxYear, maxMonth)) {
                nextMonth = maxMonth
                nextYear = maxYear
            }
        }

        _uiState.update {
            it.copy(
                selectedTab = index,
                selectedMonth = nextMonth,
                selectedYear = nextYear
            )
        }
        when (index) {
            0 -> loadCurrentMonthly(nextMonth, nextYear)
            1 -> loadWeeklyEvaluations(nextMonth, nextYear)
            2 -> loadMonthlyArchive()
        }
    }

    fun isAtMaxMonth(
        tabIndex: Int = _uiState.value.selectedTab,
        month: Int = _uiState.value.selectedMonth,
        year: Int = _uiState.value.selectedYear
    ): Boolean {
        val (maxMonth, maxYear) = if (tabIndex == 0) lastCompletedMonth() else currentMonth()
        return year > maxYear || (year == maxYear && month >= maxMonth)
    }

    fun shiftMonth(deltaMonths: Int) {
        val state = _uiState.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, state.selectedYear)
            set(Calendar.MONTH, state.selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        val nextMonth = cal.get(Calendar.MONTH) + 1
        val nextYear = cal.get(Calendar.YEAR)

        val (maxMonth, maxYear) = if (state.selectedTab == 0) lastCompletedMonth() else currentMonth()
        if (isAfter(nextYear, nextMonth, maxYear, maxMonth)) {
            return
        }

        _uiState.update { it.copy(selectedMonth = nextMonth, selectedYear = nextYear) }
        when (_uiState.value.selectedTab) {
            0 -> loadCurrentMonthly(nextMonth, nextYear)
            1 -> loadWeeklyEvaluations(nextMonth, nextYear)
            2 -> loadMonthlyArchive()
        }
    }

    private fun currentMonth(): Pair<Int, Int> {
        val now = Calendar.getInstance()
        return (now.get(Calendar.MONTH) + 1) to now.get(Calendar.YEAR)
    }

    private fun lastCompletedMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -1)
        }
        return (cal.get(Calendar.MONTH) + 1) to cal.get(Calendar.YEAR)
    }

    private fun isAfter(year: Int, month: Int, refYear: Int, refMonth: Int): Boolean {
        return year > refYear || (year == refYear && month > refMonth)
    }

    fun loadCurrentMonthly(
        month: Int = _uiState.value.selectedMonth,
        year: Int = _uiState.value.selectedYear
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getCurrentMonthlyEvaluation(month = month, year = year)
                .onSuccess { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentMonthly = data,
                            weeklyEvaluations = data.weeklyEvaluations
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadWeeklyEvaluations(
        month: Int = _uiState.value.selectedMonth,
        year: Int = _uiState.value.selectedYear
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getWeeklyEvaluations(month = month, year = year)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, weeklyEvaluations = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun calculateCurrentWeekEvaluation() {
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            val day = get(Calendar.DAY_OF_WEEK)
            val diffToMonday = if (day == Calendar.SUNDAY) -6 else Calendar.MONDAY - day
            add(Calendar.DAY_OF_MONTH, diffToMonday)
        }
        val weekStart = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        calculateWeeklyEvaluation(weekStart)
    }

    fun calculateWeeklyEvaluation(weekStart: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCalculating = true, errorMessage = null, successMessage = null) }
            repository.calculateWeeklyEvaluation(weekStart)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isCalculating = false,
                            successMessage = "Evaluasi mingguan berhasil dihitung."
                        )
                    }
                    loadWeeklyEvaluations()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isCalculating = false, errorMessage = err.message) }
                }
        }
    }

    fun loadMonthlyArchive() {
        val query = _uiState.value.searchQuery
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getMonthlyEvaluations(search = query)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, monthlyArchive = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadMonthlyArchive()
    }

    fun deleteMonthlyEvaluation(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.deleteMonthlyEvaluation(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    loadMonthlyArchive()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun resetState() {
        _uiState.value = lastCompletedMonth().let { (m, y) ->
            EvaluationUiState(
                selectedMonth = m,
                selectedYear = y
            )
        }
    }
}

class EvaluationViewModelFactory(
    private val repository: EvaluationRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EvaluationViewModel::class.java)) {
            return EvaluationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}