package com.example.chumm.core.network.interceptor

import com.example.chumm.core.network.token.RefreshTokenProvider
import com.example.chumm.core.storage.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val refreshTokenProvider: RefreshTokenProvider
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()

        tokenManager.getAccessToken()?.let { token ->
            request = request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }

        var response = chain.proceed(request)

        if (response.code == 401) {
            // Token hết hạn → gọi refresh token API
            synchronized(this) {
                response.close()
                val newToken = runBlocking {
                    refreshTokenProvider.refreshToken()
                }
                 if(newToken != null) {
                    val newRequest = request.newBuilder()
                        .removeHeader("Authorization")
                        .addHeader("Authorization", "Bearer $newToken")
                        .build()
                    return chain.proceed(newRequest)
                } else {
                    tokenManager.clearToken()
                    return response
                }
            }
        }

        return response
    }
}
