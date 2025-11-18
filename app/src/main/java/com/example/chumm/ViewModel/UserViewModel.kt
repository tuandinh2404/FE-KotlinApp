package com.example.chumm.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.profile.data.UserApi
import com.example.chumm.features.profile.data.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UserViewModel @Inject constructor(
    private val userApi: UserApi,
    private val tokenManager: TokenManager
): ViewModel() {
    private val _user = MutableStateFlow<UserProfile?>(null)
    val user: StateFlow<UserProfile?> = _user.asStateFlow()

    fun loadUser(uid: String) {
        viewModelScope.launch {
            try {
                val token = tokenManager.getAccessToken()
                if(!token.isNullOrBlank()) {
                    val response = userApi.getUsers(uid)
                    if(response.isSuccessful) {
                        _user.value = response.body()
                    }
                }
            } catch(e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearUser() {
        _user.value = null
    }

    fun updatedUserLocally(newUser: UserProfile) {
        _user.value = newUser
    }


}