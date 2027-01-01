package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.TaskApiService
import com.example.dailyplanner.helper.parseErrorMessage
import com.example.dailyplanner.helper.safeApiCall
import com.example.dailyplanner.modeldata.CompleteTaskRequest
import com.example.dailyplanner.modeldata.CreateTaskRequest
import com.example.dailyplanner.modeldata.Task
import com.example.dailyplanner.modeldata.TimelineData
import com.example.dailyplanner.modeldata.UpdateTaskRequest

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
}