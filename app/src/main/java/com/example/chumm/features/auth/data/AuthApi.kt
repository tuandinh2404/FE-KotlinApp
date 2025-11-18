package com.example.chumm.features.auth.data

import com.example.chumm.features.auth.data.DTO.CheckEmailLoginRequest
import com.example.chumm.features.auth.data.DTO.CheckEmailLoginResponse
import com.example.chumm.features.auth.data.DTO.CheckEmailRequest
import com.example.chumm.features.auth.data.DTO.CheckEmailResponse
import com.example.chumm.features.auth.data.DTO.CheckUidRequest
import com.example.chumm.features.auth.data.DTO.CheckUidResponse
import com.example.chumm.features.auth.data.DTO.LoginRequest
import com.example.chumm.features.auth.data.DTO.LoginResponse
import com.example.chumm.features.auth.data.DTO.LogoutRequest
import com.example.chumm.features.auth.data.DTO.LogoutResponse
import com.example.chumm.features.auth.data.DTO.RefreshTokenRequest
import com.example.chumm.features.auth.data.DTO.RegisterRequest
import com.example.chumm.features.auth.data.DTO.RegisterResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface AuthApi {

    @POST("api-auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api-auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api-auth/logout")
    suspend fun logout(@Body request: LogoutRequest): Response<LogoutResponse>

    @POST("api-auth/check-email")
    suspend fun checkEmail(@Body request: CheckEmailRequest): Response<CheckEmailResponse>

    @POST("api-auth/check-uid")
    suspend fun checkUid(@Body request: CheckUidRequest): Response<CheckUidResponse>

    @POST("api-auth/check-email-login")
    suspend fun checkEmailLogin(@Body request: CheckEmailLoginRequest): Response<CheckEmailLoginResponse>

    @POST("api-auth/refresh-token")
    fun refreshToken(@Body request: RefreshTokenRequest): Call<LoginResponse>

}