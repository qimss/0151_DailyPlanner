package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.RetrofitClient
import com.example.dailyplanner.apiservice.TaskApiService
import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.CompleteTaskRequest
import com.example.dailyplanner.modeldata.CreateTaskRequest
import com.example.dailyplanner.modeldata.Task
import com.example.dailyplanner.modeldata.TimelineData
import com.example.dailyplanner.modeldata.UpdateTaskRequest
import retrofit2.Response

class TaskRepository(
    private val api: TaskApiService
) {

    suspend fun getTimeline(date: String): Result<TimelineData> = safeApiCall {
        val res = api.getTimeline(date)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun getTasks(
        date: String? = null,
        category: String? = null,
        status: String? = null,
        isAiRecommended: Boolean? = null,
        unscheduled: Boolean? = null,
        goalId: Int? = null,
        search: String? = null
    ): Result<List<Task>> = safeApiCall {
        val res = api.getTasks(
            date = date,
            category = category,
            status = status,
            isAiRecommended = isAiRecommended,
            unscheduled = unscheduled,
            goalId = goalId,
            search = search?.takeIf { it.isNotBlank() }
        )
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun getTaskById(id: Int): Result<Task> = safeApiCall {
        val res = api.getTaskById(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun createTask(request: CreateTaskRequest): Result<Task> = safeApiCall {
        val res = api.createTask(request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun updateTask(id: Int, request: UpdateTaskRequest): Result<Task> = safeApiCall {
        val res = api.updateTask(id, request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun completeTask(id: Int, request: CompleteTaskRequest): Result<Task> = safeApiCall {
        val res = api.completeTask(id, request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun deleteTask(id: Int): Result<String> = safeApiCall {
        val res = api.deleteTask(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            Result.success(body.message ?: "Aktivitas Berhasil Dihapus")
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