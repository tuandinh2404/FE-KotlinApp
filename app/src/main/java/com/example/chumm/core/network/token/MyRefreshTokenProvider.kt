package com.example.chumm.core.network.token

import com.example.chumm.features.auth.data.DTO.RefreshTokenRequest
import com.example.chumm.core.network.ApiConfig
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.auth.data.AuthApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MyRefreshTokenProvider(
    private val tokenMannager : TokenManager
) : RefreshTokenProvider {

    override fun refreshToken(): String? {
        val refreshToken = tokenMannager.getRefreshToken() ?: return null

        val response = Retrofit.Builder()
            .baseUrl(ApiConfig.API_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
            .refreshToken(RefreshTokenRequest(refreshToken))
            .execute()

        return if(response.isSuccessful) {
            val newAccessToken = response.body()?.accessToken
            if (newAccessToken != null) {
                tokenMannager.saveAccessToken(newAccessToken)
            }
             newAccessToken
        } else {
            return null
        }
    }
}