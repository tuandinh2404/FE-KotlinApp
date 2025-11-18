package com.example.chumm.WebSocketManager

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.chumm.core.network.ApiConfig
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.feed.data.DTO.WebSocketMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.Timer
import java.util.TimerTask
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class SocketManager @Inject constructor(
    private val tokenManager: TokenManager
) {
    private var webSocket: WebSocket? = null
    private val client = OkHttpClient()

    private var pingTimer: Timer? = null

    private val _messages = MutableSharedFlow<WebSocketMessage>()
    val messages: SharedFlow<WebSocketMessage> = _messages.asSharedFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun connect() {
        val userId = tokenManager.getUid() ?: run {
            Log.d("WebSocket", "❌ Không tìm thấy userId")
            return
        }
        Log.d("WebSocket", "📡 Đang kết nối WebSocket...")
        if (webSocket != null) {
            Log.d("WebSocket", "⚠️ WebSocket đã tồn tại, không kết nối lại")
            return
        }
        disconnect()

        val request = Request.Builder()
            .url(ApiConfig.API_WSK)
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                Log.d("WebSocket", "✅ WebSocket đã mở kết nối")
                _isConnected.value = true

                sendAuth(userId)

                startPingInterval()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val json = JSONObject(text)
                    val type = json.getString("type")

                    when (type) {
                        "AUTH_SUCCESS" -> {
                            Log.d("WebSocket", "✅ 인증 thành công")
                        }

                        "PONG" -> {
                            Log.d("WebSocket", "✅ PONG received")
                        }

                        "LIKE_UPDATE" -> {
                            val message = WebSocketMessage(
                                type = "LIKE_UPDATE",
                                postId = json.getString("postId"),
                                likeCount = json.getInt("likeCount"),
                                userId = json.optString("userId"),
                                isLiked = json.optBoolean("isLiked"),
                            )

                            CoroutineScope(Dispatchers.Main).launch {
                                _messages.emit(message)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("WebSocket", "❌ Lỗi khi xử lý tin nhắn: ${e.message}", e)
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                Log.e("WebSocket", "❌ WebSocket lỗi", )
                _isConnected.value = false

                Handler(Looper.getMainLooper()).postDelayed({
                    connect()
                }, 5000)
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                Log.d("WebSocket", "🔌 WebSocket đã đóng: $reason (code: $code)")
                ws.close(1000, null) // Cho phép reconnect
                stopPingInterval()
                _isConnected.value = false
            }
        })
    }

    private fun sendAuth(userId: String) {
        val authMessage = JSONObject().apply {
            put("type", "AUTH")
            put("userId", userId)
        }
        webSocket?.send(authMessage.toString())
    }

    private fun startPingInterval() {
        stopPingInterval()

        pingTimer = Timer()
        pingTimer?.schedule(object : TimerTask() {
            override fun run() {
                val pingMessage = JSONObject().apply {
                    put("type", "PING")
                }
                webSocket?.send(pingMessage.toString())
            }
        }, 30000, 30000)
    }

    private fun stopPingInterval() {
        pingTimer?.cancel()
        pingTimer = null
    }

    fun disconnect() {
        stopPingInterval()
        webSocket?.close(1000, "Goodbye")
        webSocket = null
        _isConnected.value = false
    }
}