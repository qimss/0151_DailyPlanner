package com.example.dailyplanner.apiservice

import com.example.dailyplanner.modeldata.ApiResponse
import com.example.dailyplanner.modeldata.CurrentMonthlyEvaluationData
import com.example.dailyplanner.modeldata.MonthlyEvaluation
import com.example.dailyplanner.modeldata.WeeklyEvaluation
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface EvaluationApiService {

    @GET("api/evaluations/weekly")
    suspend fun getWeeklyEvaluations(
        @Query("week_start") weekStart: String? = null,
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): Response<ApiResponse<List<WeeklyEvaluation>>>

    @POST("api/evaluations/weekly/calculate")
    suspend fun calculateWeeklyEvaluation(
        @Query("week_start") weekStart: String? = null
    ): Response<ApiResponse<WeeklyEvaluation>>

    @GET("api/evaluations/monthly")
    suspend fun getMonthlyEvaluations(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<MonthlyEvaluation>>>

    @GET("api/evaluations/monthly/current")
    suspend fun getCurrentMonthlyEvaluation(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): Response<ApiResponse<CurrentMonthlyEvaluationData>>

    @GET("api/evaluations/monthly/{id}")
    suspend fun getMonthlyEvaluationById(
        @Path("id") id: Int
    ): Response<ApiResponse<MonthlyEvaluation>>

    @DELETE("api/evaluations/monthly/{id}")
    suspend fun deleteMonthlyEvaluation(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit?>>
}