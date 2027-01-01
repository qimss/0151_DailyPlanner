package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.AuthApiService
import com.example.dailyplanner.apiservice.RetrofitClient
import com.example.dailyplanner.local.TokenManager
import com.example.dailyplanner.modeldata.*
import retrofit2.Response

class AuthRepository(
    private val api: AuthApiService,
    private val tokenManager: TokenManager
) {

    fun hasActiveSession(): Boolean = tokenManager.hasActiveSession()

    suspend fun checkEmail(email: String): Result<Boolean> = safeApiCall {
        val res = api.checkEmail(email)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()!!.available)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun register(request: RegisterRequest): Result<String> = safeApiCall {
        val res = api.register(request)
        if (res.isSuccessful && res.body()?.success == true) {
            Result.success(res.body()?.message ?: "Registrasi berhasil. Silakan login.")
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun login(identifier: String, password: String): Result<User> = safeApiCall {
        val res = api.login(LoginRequest(identifier = identifier, password = password))
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            tokenManager.saveTokens(body.data.accessToken, body.data.refreshToken)
            Result.success(body.data.user)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun getProfile(): Result<User> = safeApiCall {
        val res = api.getProfile()
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun updateProfile(request: UpdateProfileRequest): Result<User> = safeApiCall {
        val res = api.updateProfile(request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<String> = safeApiCall {
        val request = UpdateProfileRequest(
            currentPassword = currentPassword,
            newPassword = newPassword,
            refreshToken = tokenManager.getRefreshToken()
        )
        val res = api.updateProfile(request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            tokenManager.clearTokens()
            tokenManager.setBiometricEnabled(false)
            Result.success(body.message ?: "Password berhasil diperbarui. Silakan login ulang.")
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun logout(): Result<String> {
        return try {
            val refreshToken = tokenManager.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                api.logout(LogoutRequest(refreshToken))
            }
            Result.success("Logout berhasil.")
        } catch (e: Exception) {
            Result.success("Logout berhasil.")
        } finally {
            tokenManager.clearTokens()
        }
    }

    suspend fun deleteAccount(password: String): Result<String> = safeApiCall {
        val refreshToken = tokenManager.getRefreshToken().orEmpty()
        val res = api.deleteAccount(DeleteAccountRequest(password = password, refreshToken = refreshToken))
        if (res.isSuccessful && res.body()?.success == true) {
            tokenManager.clearTokens()
            Result.success(res.body()?.message ?: "Berhasil Hapus")
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    private suspend fun <T> safeApiCall(call: suspend () -> Result<T>): Result<T> {
        return try {
            call()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server. Periksa koneksi internet Anda."))
        }
    }

    private fun <T> parseErrorMessage(response: Response<T>): String {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val parsed = RetrofitClient.json.decodeFromString<ApiResponse<Unit?>>(errorJson)
                parsed.message ?: "Terjadi kesalahan (${response.code()})"
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (_: Exception) {
            "Terjadi kesalahan (${response.code()})"
        }
    }
}