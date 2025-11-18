package com.example.chumm.features.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.features.auth.data.DTO.CheckEmailLoginRequest
import com.example.chumm.features.auth.data.DTO.LoginRequest
import com.example.chumm.features.auth.data.DTO.LoginResponse
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.auth.data.AuthApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Response
import javax.inject.Inject


sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(
        val message: String,
        val accessToken: String,
        val refreshToken: String,
        val user: String,
        val userId: Int,
        val name: String,

        val avatar: String
    ) : LoginUiState()
    data class Error(val error: String) : LoginUiState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authapi: AuthApi,
    private val tokenManager: TokenManager
): ViewModel() {

    private val _uiLoginState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiLoginState : StateFlow<LoginUiState> get() = _uiLoginState

    fun login(email:String, password:String) {
        viewModelScope.launch {
            _uiLoginState.value = LoginUiState.Loading
            Log.d("LoginviewModel", "Đang gửi Request đăng nhập...")
            delay(3000)

            try {
                val response: Response<LoginResponse> = authapi.login(
                    LoginRequest(email, password)
                )
                if(response.isSuccessful) {
                    response.body()?.let { body ->
                        Log.d("LoginviewModel", "Đăng Nhập thành công $body")

                        val accessToken = body.accessToken
                        val refreshToken = body.refreshToken
                        val uid = body.user?.uid
                        val userId = body.user?.id
                        val name = body.user?.firstName

                        val avatar = body.user?.profileimage
                        if (accessToken != null &&
                            refreshToken != null &&
                            uid != null &&
                            userId != null &&
                            name != null
                        ) {
                            val avatar = avatar ?: ""
                            tokenManager.saveAccessToken(accessToken)
                            tokenManager.saveRefreshToken(refreshToken)
                            tokenManager.saveUid(uid)
                            tokenManager.saveUserId(userId)
                            tokenManager.saveName(name)
                            tokenManager.saveAvatar(avatar)

                            Log.d("LoginViewModel", "Đã lưu accessToken: $accessToken")
                            Log.d("LoginViewModel", "Đã lưu refreshToken: $refreshToken")
                            Log.d("LoginViewModel", "Đã lưu uid: $uid")
                            Log.d("LoginViewModel", "Đã lưu id người dùng: $userId")
                            Log.d("LoginViewModel", "Đã lưu Tên: $name")
                            Log.d("LoginViewModel", "Đã lưu Tên: $avatar")
                            _uiLoginState.value = LoginUiState.Success(
                                message = body.message,
                                accessToken = accessToken,
                                refreshToken = refreshToken,
                                user = uid,
                                userId = userId,
                                name = name,
                                avatar = avatar
                            )
                        } else {
                            Log.e("LoginviewModel", "Thiếu dữ liệu trong body")
                            _uiLoginState.value = LoginUiState.Error("Thiếu dữ liệu trong phản hồi")
                        }
                    } ?: run {
                        Log.e("LoginviewModel", "Response body rỗng")
                        _uiLoginState.value = LoginUiState.Error("Empty Response body")
                    }
                } else {
                    Log.e("LoginviewModel", "Đăng Nhập thất bại: code=${response.code()}, message=${response.message()}")
                    _uiLoginState.value =
                        LoginUiState.Error("Error ${response.code()}: ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("LoginviewModel", "Error: ${e.message}", e)
                _uiLoginState.value =
                    LoginUiState.Error("Exception: ${e.localizedMessage ?: "Unknown error"} ")
            }
        }
    }
    private val _emailexistslogin = MutableStateFlow<Boolean?>(null)
    val emailexistslogin:StateFlow<Boolean?> get() = _emailexistslogin
    fun checkemailLogin(email: String) {
        viewModelScope.launch {
            try{
                val response = authapi.checkEmailLogin(CheckEmailLoginRequest(email))
                if(response.isSuccessful) {
                    _emailexistslogin.value = true
                    Log.d("LoginviewModel", "Email da ton tai")
                } else if(response.code() == 409) {
                    _emailexistslogin.value = false
                    Log.d("LoginviewModel", "Email chua ton tai hay dang ki")
                } else {
                    _emailexistslogin.value = null
                    Log.e("LoginviewModel", "Lỗi khi check email: ${response.code()}")
                }
            } catch( e: HttpException) {
                if(e.code() == 409) {
                    _emailexistslogin.value = true
                    Log.d("LoginviewModel", "Email chua tồn tại (HttpException 409)")
                } else {
                    _emailexistslogin.value = null
                    Log.e("LoginviewModel", "HttpException khác: ${e.code()}")
                }
            } catch(e: Exception) {
                _emailexistslogin.value = null
                Log.e("LoginviewModel", "Lỗi mạng khi check email: ${e.localizedMessage}", e)
            }
        }
    }
}