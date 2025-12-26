package dev.mfataka.parkingsystem.api

import dev.mfataka.parkingsystem.dto.LoginRequest
import dev.mfataka.parkingsystem.dto.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("/api/v1/auth/login")
    suspend fun login(@Body req: LoginRequest): Response<LoginResponse>

    @POST("/api/v1/auth/refresh")
     suspend fun refresh(): Response<LoginResponse>

    @POST("/api/v1/auth/logout")
    suspend fun logout(): Response<Unit>
}

