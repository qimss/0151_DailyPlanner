package com.example.dailyplanner.apiservice

import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.CompleteTaskRequest
import com.example.dailyplanner.modeldata.CreateTaskRequest
import com.example.dailyplanner.modeldata.Task
import com.example.dailyplanner.modeldata.TimelineData
import com.example.dailyplanner.modeldata.UpdateTaskRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TaskApiService {

    @GET("api/timeline")
    suspend fun getTimeline(
        @Query("date") date: String
    ): Response<ApiResponse<TimelineData>>

    @GET("api/tasks")
    suspend fun getTasks(
        @Query("date") date: String? = null,
        @Query("category") category: String? = null,
        @Query("status") status: String? = null,
        @Query("is_ai_recommended") isAiRecommended: Boolean? = null,
        @Query("unscheduled") unscheduled: Boolean? = null,
        @Query("goal_id") goalId: Int? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Task>>>

    @GET("api/tasks/{id}")
    suspend fun getTaskById(
        @Path("id") id: Int
    ): Response<ApiResponse<Task>>

    @POST("api/tasks")
    suspend fun createTask(
        @Body request: CreateTaskRequest
    ): Response<ApiResponse<Task>>

    @PUT("api/tasks/{id}")
    suspend fun updateTask(
        @Path("id") id: Int,
        @Body request: UpdateTaskRequest
    ): Response<ApiResponse<Task>>

    @PATCH("api/tasks/{id}/complete")
    suspend fun completeTask(
        @Path("id") id: Int,
        @Body request: CompleteTaskRequest
    ): Response<ApiResponse<Task>>

    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit?>>
}