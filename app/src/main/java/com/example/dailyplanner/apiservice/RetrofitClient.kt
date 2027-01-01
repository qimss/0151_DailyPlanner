package com.example.dailyplanner.apiservice

import com.example.dailyplanner.local.TokenManager
import com.example.dailyplanner.modeldata.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://dailyplanner-server.vercel.app/"

    val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Volatile
    private var cachedRetrofit: Retrofit? = null

    private val refreshApi: AuthApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthApiService::class.java)
    }

    fun createAuthApiService(tokenManager: TokenManager): AuthApiService {
        return getAuthenticatedRetrofit(tokenManager).create(AuthApiService::class.java)
    }

    fun createRoutineApiService(tokenManager: TokenManager): RoutineApiService {
        return getAuthenticatedRetrofit(tokenManager).create(RoutineApiService::class.java)
    }

    fun createTaskApiService(tokenManager: TokenManager): TaskApiService {
        return getAuthenticatedRetrofit(tokenManager).create(TaskApiService::class.java)
    }

    fun createGoalApiService(tokenManager: TokenManager): GoalApiService {
        return getAuthenticatedRetrofit(tokenManager).create(GoalApiService::class.java)
    }

    fun createEvaluationApiService(tokenManager: TokenManager): EvaluationApiService {
        return getAuthenticatedRetrofit(tokenManager).create(EvaluationApiService::class.java)
    }

    fun createAiApiService(tokenManager: TokenManager): AiApiService {
        return getAuthenticatedRetrofit(tokenManager).create(AiApiService::class.java)
    }

    private fun getAuthenticatedRetrofit(tokenManager: TokenManager): Retrofit {
        return cachedRetrofit ?: synchronized(this) {
            cachedRetrofit ?: buildAuthenticatedRetrofit(tokenManager).also {
                cachedRetrofit = it
            }
        }
    }

    private fun buildAuthenticatedRetrofit(tokenManager: TokenManager): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val accessToken = tokenManager.getAccessToken()

            val requestBuilder = original.newBuilder()
            if (!accessToken.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $accessToken")
            }
            chain.proceed(requestBuilder.build())
        }

        val tokenAuthenticator = object : Authenticator {
            override fun authenticate(route: Route?, response: Response): Request? {
                val path = response.request.url.encodedPath
                if (path.contains("/auth/login") || path.contains("/auth/register") || path.contains("/auth/refresh")) {
                    return null
                }

                if (responseCount(response) >= 2) {
                    return null
                }

                val refreshToken = tokenManager.getRefreshToken() ?: return null

                val newTokens = runBlocking {
                    try {
                        val refreshRes = refreshApi.refreshToken(RefreshTokenRequest(refreshToken))
                        if (refreshRes.isSuccessful) refreshRes.body()?.data else null
                    } catch (e: Exception) {
                        null
                    }
                }

                return if (newTokens != null) {
                    tokenManager.updateTokens(newTokens.accessToken, newTokens.refreshToken)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newTokens.accessToken}")
                        .build()
                } else {
                    tokenManager.clearTokens()
                    null
                }
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}