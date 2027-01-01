package com.example.dailyplanner.repository

import com.example.dailyplanner.apiservice.RoutineApiService
import com.example.dailyplanner.helper.parseErrorMessage
import com.example.dailyplanner.helper.safeApiCall
import com.example.dailyplanner.modeldata.CreateRoutineRequest
import com.example.dailyplanner.modeldata.Routine
import com.example.dailyplanner.modeldata.UpdateRoutineRequest

class RoutineRepository(
    private val api: RoutineApiService
) {

    suspend fun getRoutines(
        dayOfWeek: String? = null,
        category: String? = null,
        search: String? = null
    ): Result<List<Routine>> = safeApiCall {
        val res = api.getRoutines(
            dayOfWeek = dayOfWeek,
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

    suspend fun getRoutineById(id: Int): Result<Routine> = safeApiCall {
        val res = api.getRoutineById(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun createRoutine(request: CreateRoutineRequest): Result<Routine> = safeApiCall {
        val res = api.createRoutine(request)
        val body = res.body()
        if (res.isSuccessful && body?.success == true && body.data != null) {
            Result.success(body.data)
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }

    suspend fun updateRoutine(id: Int, request: UpdateRoutineRequest): Result<Routine> =
        safeApiCall {
            val res = api.updateRoutine(id, request)
            val body = res.body()
            if (res.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseErrorMessage(res)))
            }
        }

    suspend fun deleteRoutine(id: Int): Result<String> = safeApiCall {
        val res = api.deleteRoutine(id)
        val body = res.body()
        if (res.isSuccessful && body?.success == true) {
            Result.success(body.message ?: "Jadwal rutin berhasil dihapus.")
        } else {
            Result.failure(Exception(parseErrorMessage(res)))
        }
    }
}
