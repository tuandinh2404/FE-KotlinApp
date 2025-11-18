package com.example.chumm.features.posts

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.core.network.coroutineScope.ApplicationScope
import com.example.chumm.core.network.isNetworkCallback
import com.example.chumm.core.ui.UploadToastState
import com.example.chumm.features.posts.data.DTO.PostItem
import com.example.chumm.features.posts.data.PostsApi
import com.example.chumm.features.posts.data.multipartBody.uriMultipart
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

enum class PostState {
    Idle, Loading, Submitted, Success, Error
}

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val postsApi: PostsApi,
    private val savedStateHandle: SavedStateHandle,
    @ApplicationContext private val applicationContext: Context,
    @ApplicationScope private val externalScope: CoroutineScope
): ViewModel() {

    companion object {
        private const val POST_API_STATE_KEY = "post_api_state"
        private const val POST_CAPTION_TEXT = "post_caption_text"
        private const val POST_URIS_STRING = "post_uris_for_submission"
        private const val GALLERY_RESULT_KEY = "gallery_result"
    }

    private val _postState = savedStateHandle.getStateFlow(POST_API_STATE_KEY, PostState.Idle)
    val postState: StateFlow<PostState> = _postState

    fun resetState() {
        savedStateHandle[POST_API_STATE_KEY] = PostState.Idle
    }

    val captiontext: StateFlow<String> = savedStateHandle.getStateFlow(POST_CAPTION_TEXT, "")
    fun updateCaption(newText: String) {
        savedStateHandle[POST_CAPTION_TEXT] = newText
    }
    val urisForPost:StateFlow<List<Uri>> =
        savedStateHandle.getStateFlow(POST_URIS_STRING, emptyList<String>())
            .map { stringList ->
                stringList.mapNotNull { uriString ->
                    try {
                        Uri.parse(uriString)
                    } catch (e: Exception) {
                        null
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleUri(uri: Uri) {
        val uriString = uri.toString()
        val currentStrings = savedStateHandle.get<List<String>>(POST_URIS_STRING)?.toMutableList() ?: mutableListOf()
        if (currentStrings.contains(uriString)) {
            currentStrings.remove(uriString)
        } else {
            currentStrings.add(uriString)
        }
        savedStateHandle[POST_URIS_STRING] = currentStrings
        Log.d("PostsViewModel", "URIs for post: $currentStrings")
    }

    fun removeUri(uri: Uri) {
        val uriString = uri.toString()
        val currentStrings = savedStateHandle.get<List<String>>(POST_URIS_STRING)?.toMutableList() ?: mutableListOf()
        if(currentStrings.remove(uriString)) {
            savedStateHandle[POST_URIS_STRING] = currentStrings
            Log.d("PostsViewModel", "URIs for post after removal: $currentStrings")
        }
    }

    fun clearUris() {
        savedStateHandle[POST_URIS_STRING] = emptyList<String>()
        savedStateHandle[POST_CAPTION_TEXT] = ""
        Log.d("PostsViewModel", "Xóa tất cả các URI.")
    }



    internal val imCommingUrisFromGallery: StateFlow<List<Uri>> =
        savedStateHandle.getStateFlow<List<String>>(GALLERY_RESULT_KEY, emptyList<String>())
            .map { stringList ->
                stringList.mapNotNull { uriString ->
                    try {
                        Uri.parse(uriString)
                    } catch (e: Exception) {
                        null
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    fun processIncomingUrisFromGallery() {
        val incomingUris = imCommingUrisFromGallery.value
        if(incomingUris.isNotEmpty()) {
            Log.d("PostsViewModel", "Processing incoming URIs from gallery: $incomingUris")
            val currentPostUris = savedStateHandle.get<List<String>>(POST_URIS_STRING)?.toMutableSet() ?: mutableSetOf()
            incomingUris.forEach { uri ->
                currentPostUris.add(uri.toString())
            }
            savedStateHandle[POST_URIS_STRING] = currentPostUris.toList()

            savedStateHandle[GALLERY_RESULT_KEY] = emptyList<Uri>()
            Log.d("PostsViewModel", "Cleared gallery result: ${incomingUris}")

        }
    }

    fun setGalleryResultInSavedState(uris: List<Uri>) {
        val urisString = uris.map { it.toString() }
        Log.d("PostsViewModel", "setGalleryResultInSavedState called with URIs: $urisString")
        // Đặt giá trị vào SavedStateHandle với key mà incomingUrisFromGallery đang lắng nghe.
        // Điều này sẽ kích hoạt `incomingUrisFromGallery` phát ra giá trị mới,
        // và sau đó `processIncomingUrisFromGallery` sẽ được gọi từ CreatePostScreen.
        savedStateHandle[GALLERY_RESULT_KEY] = urisString
    }


    private val _post = MutableStateFlow<List<PostItem>>(emptyList())
    val post: StateFlow<List<PostItem>> = _post.asStateFlow()


    fun createPost() {
        val currentCaptionStyle = captiontext.value
        val currentUris = urisForPost.value

        if(currentCaptionStyle.isBlank() && currentUris.isEmpty()) {
            Log.w("PostRequest", "Không có nội dung để gửi")
            savedStateHandle[POST_API_STATE_KEY] = PostState.Error
            return

        }
        savedStateHandle[POST_API_STATE_KEY] = PostState.Loading
        Log.d("PostsViewModel", "Trạng thái: Loading.")

        externalScope.launch {
            savedStateHandle[POST_API_STATE_KEY] = PostState.Loading
            Log.d("PostRequest", "Đang gửi bài đăng... Caption: $currentCaptionStyle, Uris: ${currentUris.size}")

            val hasNetWork = applicationContext.isNetworkCallback()
            if(!hasNetWork) {
                Log.w("PostRequest", "Chờ mạng")
                savedStateHandle[POST_API_STATE_KEY] = PostState.Error
                return@launch
            }
            try {

                val captionPart = currentCaptionStyle.toRequestBody("text/plain".toMediaTypeOrNull())
                // uris -> Multipart parts
                val mediaParts = currentUris.mapNotNull { uri ->
                    try{
                        uriMultipart(applicationContext, uri)
                    } catch (e: Exception) {
                        Log.e("Post_Api", "Exception: ${e.message}")
                        null
                    }
                }
                if(currentUris.isNotEmpty() && mediaParts.isEmpty()) {
                    Log.w("Post_Api", "Không có ảnh để gửi")
                    savedStateHandle[POST_API_STATE_KEY] = PostState.Error
                    return@launch
                }

                val response = postsApi.CreatePost(captionPart, mediaParts)
                if(response.isSuccessful) {
                    val data = response.body()
                    if(data != null) {
                        Log.d("Post_Api", "Dang thanh cong: ${data.postId}")
                        UploadToastState.showSuccess()
                        withContext(Dispatchers.Main) {
                            clearUris()
                        }
                    } else {
                        Log.e("Post_Api", "Response body null")
                        savedStateHandle[POST_API_STATE_KEY] = PostState.Error
                    }
                } else {
                    Log.e("Post_Api", "Error: ${response.errorBody()?.string()}")
                    savedStateHandle[POST_API_STATE_KEY] = PostState.Error
                }
            } catch(e: Exception) {
                Log.e("Post(Api", "Exception: ${e.message}")
                savedStateHandle[POST_API_STATE_KEY] =PostState.Error
            }
        }
    }
}