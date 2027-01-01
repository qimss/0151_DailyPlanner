package com.example.dailyplanner.apiservice

import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.CreateGoalRequest
import com.example.dailyplanner.modeldata.UpdateGoalRequest
import com.example.dailyplanner.modeldata.WeeklyGoal
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface GoalApiService {

    @GET("api/goals")
    suspend fun getGoals(
        @Query("week_start") weekStart: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<WeeklyGoal>>>

    @GET("api/goals/{id}")
    suspend fun getGoalById(
        @Path("id") id: Int
    ): Response<ApiResponse<WeeklyGoal>>

    @POST("api/goals")
    suspend fun createGoal(
        @Body request: CreateGoalRequest
    ): Response<ApiResponse<WeeklyGoal>>

    @PUT("api/goals/{id}")
    suspend fun updateGoal(
        @Path("id") id: Int,
        @Body request: UpdateGoalRequest
    ): Response<ApiResponse<WeeklyGoal>>

    @DELETE("api/goals/{id}")
    suspend fun deleteGoal(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit?>>
}