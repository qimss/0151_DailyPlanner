package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.AiApiService
import com.example.dailyplanner.apiservice.RetrofitClient
import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.RecommendSlotsData
import com.example.dailyplanner.modeldata.RecommendSlotsRequest
import com.example.dailyplanner.modeldata.RescheduleData
import com.example.dailyplanner.modeldata.RescheduleRequest
import com.example.dailyplanner.modeldata.Task
import retrofit2.Response

class AiRepository(
    private val api: AiApiService
) {

    suspend fun getAiTasks(
        date: String? = null,
        category: String? = null,
        status: String? = null,
        search: String? = null
    ): Result<List<Task>> = safeApiCall {
        val res = api.getAiTasks(
            date = date,
            category = category,
            status = status,
            search = search?.takeIf { it.isNotBlank() }
        )
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun recommendSlots(request: RecommendSlotsRequest): Result<RecommendSlotsData> = safeApiCall {
        val res = api.recommendSlots(request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun rescheduleTask(request: RescheduleRequest): Result<RescheduleData> = safeApiCall {
        val res = api.rescheduleTask(request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun deleteAiTask(id: Int): Result<String> = safeApiCall {
        val res = api.deleteAiTask(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            Result.success(body.message ?: "Jadwal AI Berhasil Dihapus")
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    private suspend fun <T> safeApiCall(call: suspend () -> Result<T>): Result<T> {
        return try {
            call()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server AI. Periksa koneksi internet Anda."))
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
