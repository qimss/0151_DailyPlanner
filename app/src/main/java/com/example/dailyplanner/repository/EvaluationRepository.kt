package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.EvaluationApiService
import com.example.dailyplanner.apiservice.RetrofitClient
import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.CurrentMonthlyEvaluationData
import com.example.dailyplanner.modeldata.MonthlyEvaluation
import com.example.dailyplanner.modeldata.WeeklyEvaluation
import retrofit2.Response

class EvaluationRepository(
    private val api: EvaluationApiService
) {

    suspend fun getWeeklyEvaluations(
        weekStart: String? = null,
        month: Int? = null,
        year: Int? = null
    ): Result<List<WeeklyEvaluation>> = safeApiCall {
        val res = api.getWeeklyEvaluations(
            weekStart = weekStart?.takeIf { it.isNotBlank() },
            month = month,
            year = year
        )
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun calculateWeeklyEvaluation(
        weekStart: String? = null
    ): Result<WeeklyEvaluation> = safeApiCall {
        val res = api.calculateWeeklyEvaluation(weekStart?.takeIf { it.isNotBlank() })
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun getMonthlyEvaluations(
        month: Int? = null,
        year: Int? = null,
        search: String? = null
    ): Result<List<MonthlyEvaluation>> = safeApiCall {
        val res = api.getMonthlyEvaluations(
            month = month,
            year = year,
            search = search?.takeIf { it.isNotBlank() }
        )
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun getCurrentMonthlyEvaluation(
        month: Int? = null,
        year: Int? = null
    ): Result<CurrentMonthlyEvaluationData> = safeApiCall {
        val res = api.getCurrentMonthlyEvaluation(month = month, year = year)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun getMonthlyEvaluationById(id: Int): Result<MonthlyEvaluation> = safeApiCall {
        val res = api.getMonthlyEvaluationById(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun deleteMonthlyEvaluation(id: Int): Result<String> = safeApiCall {
        val res = api.deleteMonthlyEvaluation(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            Result.success(body.message ?: "Evaluasi bulanan berhasil dihapus.")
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