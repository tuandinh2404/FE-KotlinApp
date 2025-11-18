package com.example.chumm.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.features.auth.data.DTO.LogoutRequest
import com.example.chumm.WebSocketManager.SocketManager
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.auth.data.AuthApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogoutViewModel @Inject constructor(
    private  val authapi: AuthApi,
    private val tokenManager: TokenManager,
    private val socketManager: SocketManager
): ViewModel() {

    fun Logout(onDone: () -> Unit) {
        viewModelScope.launch {
            try {
                val refresh = tokenManager.getRefreshToken()
                if(!refresh.isNullOrBlank()) {
                    authapi.logout(LogoutRequest(refresh))
                }
            } catch(_:Exception) {

            } finally {
                socketManager.disconnect()
                tokenManager.clearToken()
                onDone()
            }
        }
    }
}