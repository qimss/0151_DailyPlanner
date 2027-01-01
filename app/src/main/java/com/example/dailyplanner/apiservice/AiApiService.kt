package com.example.dailyplanner.apiservice

import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.RecommendSlotsData
import com.example.dailyplanner.modeldata.RecommendSlotsRequest
import com.example.dailyplanner.modeldata.RescheduleData
import com.example.dailyplanner.modeldata.RescheduleRequest
import com.example.dailyplanner.modeldata.Task
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AiApiService {

    @GET("api/ai/tasks")
    suspend fun getAiTasks(
        @Query("date") date: String? = null,
        @Query("category") category: String? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Task>>>

    @POST("api/ai/recommend-slots")
    suspend fun recommendSlots(
        @Body request: RecommendSlotsRequest
    ): Response<ApiResponse<RecommendSlotsData>>

    @PUT("api/ai/reschedule")
    suspend fun rescheduleTask(
        @Body request: RescheduleRequest
    ): Response<ApiResponse<RescheduleData>>

    @DELETE("api/ai/tasks/{id}")
    suspend fun deleteAiTask(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit?>>
}
