package com.example.chumm.features.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.profile.data.GetUserPosts
import com.example.chumm.features.profile.data.UpdateProfileRequest
import com.example.chumm.features.profile.data.UserApi
import com.example.chumm.features.profile.data.UserProfile
import com.example.chumm.features.tweet.data.GetTweetResponse
import com.example.chumm.features.tweet.data.TweetApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userApi: UserApi,
    private val tweetApi: TweetApi,
    private val tokenManager: TokenManager
): ViewModel() {

    private val _name = MutableStateFlow<String?>(null)
    val name: StateFlow<String?> = _name.asStateFlow()

    private val _uid = MutableStateFlow<String?>(null)
    val uid: StateFlow<String?> = _uid.asStateFlow()

    private val _avatar = MutableStateFlow<String?>(null)
    val avatar: StateFlow<String?> = _avatar.asStateFlow()

    init {
        _name.value = tokenManager.getName()
        _uid.value = tokenManager.getUid()
        _avatar.value = tokenManager.getAvatar()
    }

    private fun getAuthHeader() = "Bearer ${tokenManager.getAccessToken()}"


    private val _mypost = MutableStateFlow<List<GetUserPosts>>(emptyList())
    val mypost: StateFlow<List<GetUserPosts>> = _mypost.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()


    private var currentPage = 0
    private var hasMoreData = true


    fun getPostUser() {
        viewModelScope.launch {
            _isLoading.value = true
            currentPage = 0
            hasMoreData = true
            try {
                val userId = tokenManager.getUserId()
                Log.d("ProfileUserPost", "➡️ Gửi request với userId = $userId")

                if (userId == null) {
                    Log.e("ProfileUserPost", "❌ Không tìm thấy userId trong TokenManager")
                    _isLoading.value = false
                    return@launch
                }

                val response = userApi.getPostUsers(
                    userId = userId,
                    page = 0,
                    limit = 20
                )
                if (response.isSuccessful) {
                    val posts = response.body() ?: emptyList()
                    _mypost.value = posts
                    hasMoreData = posts.size == 20
                } else {
                    Log.e("ProfileUserPost", "Error ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("ProfileUserPost", "Error loading post", e)
            } finally {
                _isLoading.value = false
            }
        }
    }



    fun loadMorePosts() {
        if (_isLoadingMore.value || !hasMoreData) return

        viewModelScope.launch {
            _isLoadingMore.value = true
            currentPage++

            val userId = tokenManager.getUserId()

            if (userId == null) {
                Log.e("ProfileUserPost", "❌ Không tìm thấy userId trong TokenManager")
                _isLoadingMore.value = false
                return@launch
            }

            try {
                val response = userApi.getPostUsers(
                    userId = userId,
                    page = currentPage,
                    limit = 20
                )
                if (response.isSuccessful) {
                    val posts = response.body() ?: emptyList()
                    _mypost.value = _mypost.value + posts
                    hasMoreData = posts.size == 20
                } else {
                    currentPage--
                }
            } catch (e: Exception) {
                Log.e("ProfileUserPost", "Error loading more posts", e)
                currentPage--
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    fun getUserProfile() {
        viewModelScope.launch {
            try {
                val token = tokenManager.getAccessToken() ?: ""
                val uid = tokenManager.getUid() ?: ""

                Log.d("ProfileUserPost", "➡️ Gửi request với token = $token, uid = $uid")

                if(token.isEmpty() || uid.isEmpty()) {
                    Log.d("ProfileUserPost", "❌ Không tìm thấy token hoặc uid trong TokenManager")
                    return@launch
                }

                val response = userApi.getUsers(
                    uid = uid
                )
                if (response.isSuccessful) {
                    _userProfile.value = response.body()
                    Log.d("ProfileUserPost", "✅ Lấy thành công")
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("ProfileUserPost", "Lỗi tại getUsers ${response.code()}: $errorBody")
                }
            } catch (e: Exception) {
                Log.e("ProfileUserPost", "Error loading post", e)
            }
        }

    }

    fun updateProfile(
        firstname: String? = null,
        bio: String? = null,
        profileimage: String? = null
    ) {
        viewModelScope.launch {
            try {
                val uid = tokenManager.getUid() ?: ""

                val current = _userProfile.value

                val newFirstname = firstname ?: current?.firstname ?: ""
                val newBio = bio ?: current?.bio
                val newProfileImage = profileimage ?: current?.profileimage
                val response = userApi.updateProfile(
                    request = UpdateProfileRequest(
                        firstname = newFirstname,
                        uid = uid,
                        bio = newBio,
                        profileimage = newProfileImage
                    )
                )
                if (response.isSuccessful) {
                    val updateProfile = response.body()
                    _userProfile.value = updateProfile
                    Log.d("UpdatedProfileUserPost", "✅ Cập nhật thành công")

                    updateProfile?.let {
                        it.firstname?.let { name ->
                            tokenManager.saveName(name)
                            Log.d("UpdatedProfileUserPost", "Đã lưu firstname: $name")
                        }
                        it.uid?.let { uid ->
                            tokenManager.saveUid(uid)
                            Log.d("UpdatedProfileUserPost", "Đã lưu uid: $uid")
                        }
                        it.profileimage?.let { avatar ->
                            tokenManager.saveAvatar(avatar)
                            Log.d("UpdatedProfileUserPost", "Đã lưu avatar: $avatar")
                        }
                    }
                } else {
                    Log.e("UpdatedProfileUserPost", "Lỗi ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("UpdatedProfileUserPost", "Error loading post", e)
            }
        }
    }

    private val _myTweetPost = MutableStateFlow<GetTweetResponse?>(null)
    val myTweetPost: StateFlow<GetTweetResponse?> = _myTweetPost.asStateFlow()

    fun getTweet(postId: Int) {
        viewModelScope.launch {
            try {
                val response = tweetApi.getTweetPost(postId)
                _myTweetPost.value = response.body()
            } catch (e: Exception) {
                Log.e("TweetDebu", "Error loading post", e)
            }
        }
    }


    private val _pagerIndexMap = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val pagerIndexMap: StateFlow<Map<Int, Int>> = _pagerIndexMap.asStateFlow()

    fun saveVideoState(postId: Int, mediaIndex: Int) {
        _pagerIndexMap.value = _pagerIndexMap.value.toMutableMap().apply {
            put(postId, mediaIndex)
        }
    }

    //    fun setIndex(postId: Int, index: Int) {
//        _pagerIndexMap.value[postId] = index
//    }
    fun getIndex(postId: Int): Int {
        return _pagerIndexMap.value[postId] ?: 0
    }

}