package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.AiApiService
import com.example.dailyplanner.helper.parseErrorMessage
import com.example.dailyplanner.helper.safeApiCall
import com.example.dailyplanner.modeldata.RecommendSlotsData
import com.example.dailyplanner.modeldata.RecommendSlotsRequest
import com.example.dailyplanner.modeldata.RescheduleData
import com.example.dailyplanner.modeldata.RescheduleRequest
import com.example.dailyplanner.modeldata.Task

private const val AI_NETWORK_ERROR =
    "Gagal terhubung ke server AI. Periksa koneksi internet Anda."

class AiRepository(
    private val api: AiApiService
) {

    suspend fun getAiTasks(
        date: String? = null,
        category: String? = null,
        status: String? = null,
        search: String? = null
    ): Result<List<Task>> = safeApiCall(AI_NETWORK_ERROR) {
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

    suspend fun recommendSlots(request: RecommendSlotsRequest): Result<RecommendSlotsData> =
        safeApiCall(AI_NETWORK_ERROR) {
            val res = api.recommendSlots(request)
            val body = res.body()
            if (res.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseErrorMessage(res)))
            }
        }

    suspend fun rescheduleTask(request: RescheduleRequest): Result<RescheduleData> =
        safeApiCall(AI_NETWORK_ERROR) {
            val res = api.rescheduleTask(request)
            val body = res.body()
            if (res.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseErrorMessage(res)))
            }
        }

    suspend fun deleteAiTask(id: Int): Result<String> = safeApiCall(AI_NETWORK_ERROR) {
        val res = api.deleteAiTask(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            Result.success(body.message ?: "Jadwal AI Berhasil Dihapus")
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }
}
