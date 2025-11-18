package com.example.chumm.features.profile

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.features.profile.data.UserApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


sealed class FollowStatus {
    object NotFollowing: FollowStatus()
    object Followed: FollowStatus()
    object Mutual: FollowStatus()
    object Loading : FollowStatus()
    data class Error(val message: String) : FollowStatus()
}

@HiltViewModel
class FollowViewModel @Inject constructor(
    private val api: UserApi
): ViewModel() {
    private val _status = MutableStateFlow<FollowStatus>(FollowStatus.Loading)
    val status: StateFlow<FollowStatus> = _status

    private fun mapStatus(status: String?): FollowStatus {
        return when (status) {
            "not_following" -> FollowStatus.NotFollowing
            "followed" -> FollowStatus.Followed
            "mutual" -> FollowStatus.Mutual
            else -> FollowStatus.Error("Unknown status: $status")
        }
    }

    fun loadRelationship(userId: Int) {
        viewModelScope.launch {
            try {
                val response = api.relationshipStatus(userId)
                if(response.isSuccessful) {
                    _status.value = mapStatus(response.body()?.status)
                } else {
                    _status.value = FollowStatus.Error("API Error")
                }
            } catch (e: Exception) {
                _status.value = FollowStatus.Error(e.message ?: "Error")
            }
        }
    }

    fun followUser(userId: Int) {
        viewModelScope.launch {
            try {
                val response = api.followUser(userId)
                if(response.isSuccessful) {
                    _status.value = mapStatus(response.body()?.status)
                } else {
                    _status.value = FollowStatus.Error("Follow Error")
                }
            } catch (e: Exception) {
                _status.value = FollowStatus.Error(e.message ?: "Error")
            }
        }
    }

    fun deleteFollow(userId: Int) {
        viewModelScope.launch {
            try {
                val response = api.unfollowUser(userId)
                if(response.isSuccessful) {
                    _status.value = FollowStatus.NotFollowing
                } else {
                    _status.value = FollowStatus.Error("Unfollow Error")
                }
            } catch (e: Exception) {
                _status.value = FollowStatus.Error(e.message ?: "Error")
            }
        }
    }

}