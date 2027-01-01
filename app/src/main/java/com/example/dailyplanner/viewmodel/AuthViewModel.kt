package com.example.dailyplanner.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.dailyplanner.modeldata.*
import com.example.dailyplanner.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isLoggedIn = repository.hasActiveSession())
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun checkEmailAvailability(email: String) {
        viewModelScope.launch {
            repository.checkEmail(email)
                .onSuccess { available ->
                    _uiState.update { it.copy(isEmailAvailable = available) }
                }
                .onFailure {
                    _uiState.update { it.copy(isEmailAvailable = null) }
                }
        }
    }

    fun register(
        nickname: String,
        email: String,
        password: String,
        wakeTime: String? = null,
        sleepTime: String? = null,
        productiveStart: String? = null,
        productiveEnd: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            val request = RegisterRequest(
                nickname = nickname,
                email = email,
                password = password,
                wakeTime = wakeTime,
                sleepTime = sleepTime,
                productiveStart = productiveStart,
                productiveEnd = productiveEnd
            )
            repository.register(request)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun login(identifier: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.login(identifier, password)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(isLoading = false, isLoggedIn = true, user = user)
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getProfile()
                .onSuccess { user ->
                    _uiState.update { it.copy(isLoading = false, user = user) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateProfile(request: UpdateProfileRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.updateProfile(request)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = user,
                            successMessage = "Profil berhasil diperbarui."
                        )
                    }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        onPasswordChanged: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            repository.changePassword(currentPassword, newPassword)
                .onSuccess { msg ->
                    _uiState.value = AuthUiState(isLoggedIn = false, successMessage = msg)
                    onPasswordChanged()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.logout()
            _uiState.value = AuthUiState(isLoggedIn = false) // Reset total state ViewModel
            onLoggedOut()
        }
    }

    fun deleteAccount(password: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.deleteAccount(password)
                .onSuccess { msg ->
                    _uiState.value = AuthUiState(isLoggedIn = false, successMessage = msg)
                    onDeleted()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}

class AuthViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}