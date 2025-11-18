package com.example.chumm.features.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.features.auth.data.DTO.CheckEmailRequest
import com.example.chumm.features.auth.data.DTO.CheckUidRequest
import com.example.chumm.features.auth.data.DTO.RegisterRequest
import com.example.chumm.features.auth.data.DTO.RegisterResponse
import com.example.chumm.features.auth.data.AuthApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject

sealed class RegisterUiState {
    object Idle : RegisterUiState()
    object Loading : RegisterUiState()
    data class Success(val message: String) : RegisterUiState()
    data class Error(val error: String) : RegisterUiState()
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authapi : AuthApi
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState : StateFlow<RegisterUiState> get() = _uiState

    fun register(email: String, password: String, firstName: String, uid:String) {
        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading
            Log.d("RegisterViewModel", "Đang gửi request đăng ký...")
            delay(3000)

            try {
                val response: Response<RegisterResponse> = authapi.register(
                    RegisterRequest(email, password, firstName, uid)
                )
                if(response.isSuccessful) {
                    val body = response.body()
                    Log.d("RegisterViewModel", "Đăng ký thành công: $body")
                    if(body != null) {
                        _uiState.value = RegisterUiState.Success(body.message)
                    } else {
                        Log.e("RegisterViewModel", "Response body rỗng")
                        _uiState.value = RegisterUiState.Error("Empty Response body")
                    }
                } else {
                    Log.e("RegisterViewModel", "Đăng ký thất bại: code=${response.code()}, message=${response.message()}")
                    _uiState.value =
                        RegisterUiState.Error("Error ${response.code()}: ${response.message()}")
                }
            } catch(e: Exception) {
                Log.e("RegisterViewModel", "Error: ${e.message}", e)
                _uiState.value =
                    RegisterUiState.Error("Exception: ${e.localizedMessage ?: "Unknown error"} ")
            }
        }
    }
    private val _emailexists = MutableStateFlow<Boolean?>(null)
    val emailExists:StateFlow<Boolean?> get() = _emailexists
    fun checkEmail(email: String) {
        viewModelScope.launch {
            try {
                val response = authapi.checkEmail(CheckEmailRequest(email))
                if (response.isSuccessful) {
                    // Nếu gọi thành công, email chưa tồn tại
                    _emailexists.value = false
                    Log.d("RegisterViewModel", "Email chưa tồn tại")
                } else if (response.code() == 409) {
                    // Nếu server trả về 409 => email đã tồn tại
                    _emailexists.value = true
                    Log.d("RegisterViewModel", "Email đã tồn tại (409)")
                } else {
                    // Các lỗi khác
                    _emailexists.value = null
                    Log.e("RegisterViewModel", "Lỗi khi check email: ${response.code()}")
                }
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 409) {
                    _emailexists.value = true
                    Log.d("RegisterViewModel", "Email đã tồn tại (HttpException 409)")
                } else {
                    _emailexists.value = null
                    Log.e("RegisterViewModel", "HttpException khác: ${e.code()}")
                }
            } catch (e: Exception) {
                _emailexists.value = null
                Log.e("RegisterViewModel", "Lỗi mạng khi check email: ${e.localizedMessage}", e)
            }
        }
    }
    fun resetEmailExists() {
        _emailexists.value = null
    }

    private val _uidexists = MutableStateFlow<Boolean?>(null)
    val uidExists:StateFlow<Boolean?> get() = _uidexists
    fun checkUid(uid: String) {
        viewModelScope.launch {
            try {
                val response = authapi.checkUid(CheckUidRequest(uid))
                if(response.isSuccessful) {
                    _uidexists.value = false
                    Log.d("RegisterViewModel", "Uid chưa tồn tại")
                } else if(response.code() == 409) {
                    _uidexists.value = true
                    Log.d("RegisterViewModel", "Uid đã tồn tại(409)")
                } else{
                    _uidexists.value = null
                    Log.e("RegisterViewModel", "Lỗi khi check Uid: ${response.code()}")
                }
            } catch (e :retrofit2.HttpException) {
                if(e.code() ==409) {
                    _uidexists.value = true
                    Log.d("RegisterViewModel", "Uid đã tồn tại (HttpException409)")
                } else {
                    _uidexists.value = null
                    Log.e("RegisterViewModel", "HttpException khác: ${e.code()}")
                }
            } catch (e: Exception) {
                _uidexists.value = null
                Log.e("RegisterViewModel", "Lỗi mạng khi check email: ${e.localizedMessage}", e)
            }
        }
    }
    fun resetUidExists() {
        _uidexists.value = null
    }

}
