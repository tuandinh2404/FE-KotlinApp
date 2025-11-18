package com.example.chumm.core.network.token

interface RefreshTokenProvider {
    fun refreshToken(): String?
}
