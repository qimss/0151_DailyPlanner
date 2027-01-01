package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.GoalApiService
import com.example.dailyplanner.helper.parseErrorMessage
import com.example.dailyplanner.helper.safeApiCall
import com.example.dailyplanner.modeldata.CreateGoalRequest
import com.example.dailyplanner.modeldata.UpdateGoalRequest
import com.example.dailyplanner.modeldata.WeeklyGoal

class GoalRepository(
    private val api: GoalApiService
) {

    suspend fun getGoals(
        weekStart: String? = null,
        category: String? = null,
        search: String? = null
    ): Result<List<WeeklyGoal>> = safeApiCall {
        val res = api.getGoals(
            weekStart = weekStart?.takeIf { it.isNotBlank() },
            category = category,
            search = search?.takeIf { it.isNotBlank() }
        )
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun getGoalById(id: Int): Result<WeeklyGoal> = safeApiCall {
        val res = api.getGoalById(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun createGoal(request: CreateGoalRequest): Result<WeeklyGoal> = safeApiCall {
        val res = api.createGoal(request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun updateGoal(id: Int, request: UpdateGoalRequest): Result<WeeklyGoal> = safeApiCall {
        val res = api.updateGoal(id, request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun deleteGoal(id: Int): Result<String> = safeApiCall {
        val res = api.deleteGoal(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            Result.success(body.message ?: "Target Berhasil Dihapus")
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }
}