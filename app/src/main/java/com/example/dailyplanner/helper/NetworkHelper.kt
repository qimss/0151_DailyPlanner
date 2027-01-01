package com.example.dailyplanner.helper

import com.example.dailyplanner.apiservice.RetrofitClient
import com.example.dailyplanner.modeldata.ApiResponse
import retrofit2.Response

private const val DEFAULT_NETWORK_ERROR =
    "Gagal terhubung ke server. Periksa koneksi internet Anda."

suspend fun <T> safeApiCall(
    networkErrorMessage: String = DEFAULT_NETWORK_ERROR,
    call: suspend () -> Result<T>
): Result<T> {
    return try {
        call()
    } catch (_: Exception) {
        Result.failure(Exception(networkErrorMessage))
    }
}

fun <T> parseErrorMessage(response: Response<T>): String {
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
