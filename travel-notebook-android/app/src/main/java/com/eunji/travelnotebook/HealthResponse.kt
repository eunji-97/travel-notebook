package com.eunji.travelnotebook

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class HealthResponse(val status: String)
data class KakaoLoginRequest(val accessToken: String)
data class AuthenticatedUser(val id: Long, val nickname: String, val avatarUrl: String?, val inviteCode: String)
data class KakaoLoginResponse(val user: AuthenticatedUser)

interface ApiService {
    @GET("api/health")
    suspend fun health(): HealthResponse

    @POST("api/auth/kakao")
    suspend fun loginWithKakao(@Body request: KakaoLoginRequest): KakaoLoginResponse
}

object Api {
    val service: ApiService = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
