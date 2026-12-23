package com.example.dailyplanner.apiservice

import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.CreateRoutineRequest
import com.example.dailyplanner.modeldata.Routine
import com.example.dailyplanner.modeldata.UpdateRoutineRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RoutineApiService {

    @GET("api/routines")
    suspend fun getRoutines(
        @Query("day_of_week") dayOfWeek: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Routine>>>

    @GET("api/routines/{id}")
    suspend fun getRoutineById(
        @Path("id") id: Int
    ): Response<ApiResponse<Routine>>

    @POST("api/routines")
    suspend fun createRoutine(
        @Body request: CreateRoutineRequest
    ): Response<ApiResponse<Routine>>

    @PUT("api/routines/{id}")
    suspend fun updateRoutine(
        @Path("id") id: Int,
        @Body request: UpdateRoutineRequest
    ): Response<ApiResponse<Routine>>

    @DELETE("api/routines/{id}")
    suspend fun deleteRoutine(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit?>>
}
