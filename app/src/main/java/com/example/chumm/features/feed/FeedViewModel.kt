package com.example.chumm.features.feed

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.ExoPlayer
import com.example.chumm.WebSocketManager.SocketManager
import com.example.chumm.core.storage.TokenManager
import com.example.chumm.features.feed.data.DTO.GetPostResponse
import com.example.chumm.features.feed.data.DTO.WebSocketMessage
import com.example.chumm.features.feed.data.FeedApi
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedApi: FeedApi,
    private val wsManager: SocketManager,
    @ApplicationContext private val context: Context,
    private val savedStateHandle: SavedStateHandle,
    private val tokenManager: TokenManager
): ViewModel() {

    init {
        wsManager.connect()

        viewModelScope.launch {
            wsManager.messages.collect { message ->
                when (message.type) {
                    "LIKE_UPDATE" -> handleLikeUpdate(message)
                }
            }
        }
    }

    private val playerCache = mutableMapOf<String, ExoPlayer>()

    val playBackPositions = mutableMapOf<String, Long>()

    private val thumbnailCache = mutableMapOf<String, Bitmap?>()

    fun getOrCreatePlayer(context: Context, url: String): ExoPlayer {
        return playerCache.getOrPut(url) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(url))
                prepare()
                repeatMode = ExoPlayer.REPEAT_MODE_ONE
                playBackPositions[url]?.let { position ->
                    seekTo(position)
                }
            }
        }
    }

    suspend fun getThumbnail(url: String): Bitmap? {
        thumbnailCache[url]?.let { return it }

        return withContext(Dispatchers.IO)  {
            try {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(url, HashMap())
                val bitmap = retriever.getFrameAtTime(
                    0,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                )
                retriever.release()
                thumbnailCache[url] = bitmap
                bitmap
            } catch(e: Exception) {
                Log.e("FeedViewModel", "Error getting thumbnail", e)
                null
            }
        }
    }

    fun savePlayBackPosition(url: String, position: Long) {
        playBackPositions[url] = position
    }

    fun pauseAllPlayer() {
        playerCache.forEach { (url, player) ->
            if(player.isPlaying) {
                savePlayBackPosition(url, player.currentPosition)
                player.pause()
            }
        }
    }

    fun releaseAllPlayers() {
        playerCache.forEach { (url, player) ->
            try {
                if(player.playbackState != Player.STATE_IDLE) {
                    playBackPositions[url] = player.currentPosition
                }
                player.stop()
                player.release()
            } catch (e: Exception) {
                Log.e("FeedViewModel", "Error releasing player", e)
            }
        }
        playerCache.clear()
    }




    private val _isNetworkAvailable = MutableStateFlow(true)
    val isNetworkAvailable = _isNetworkAvailable.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private var currentPage = 0

    private var hasMoreData = true


    private val _getFeed = MutableStateFlow<List<GetPostResponse>>(emptyList())
    val getFeed = _getFeed.asStateFlow()
    fun getFeed() {
        viewModelScope.launch {
            _isLoading.value = true
            currentPage = 0
            hasMoreData = true
            try {
                val response = feedApi.getFeed(
                    page = 0,
                    limit = 13
                )
                if(response.isSuccessful) {
                    val posts = response.body() ?: emptyList()
                    _getFeed.value = posts
                    hasMoreData = posts.size == 13
                } else {
                    Log.e("FeedDebug", "Error ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("FeedDebug", "Error loading post", e)
            } finally {
                _isLoading.value = false

            }
        }

    }
    fun loadMorePosts() {
        if (_isLoadingMore.value || !hasMoreData) return

        viewModelScope.launch {
            _isLoadingMore.value = true
            currentPage ++
            val nextPage = currentPage


                try {
                val response = feedApi.getFeed(
                    page = nextPage,
                    limit = 13
                )
                if (response.isSuccessful) {
                    val newPosts = response.body() ?: emptyList()
                    if(newPosts.isNotEmpty()) {
                        _getFeed.value = _getFeed.value + newPosts
                        hasMoreData = newPosts.size == 13
                        Log.d("FeedViewModel", "Loaded page=$nextPage, total=${_getFeed.value.size}")
                    } else {
                        Log.d("FeedViewModel", "No more newPosts to load")
                        hasMoreData = false
                    }
                } else {
                    Log.e("FeedViewModel", "Error loading more posts: ${response.code()}")
                    currentPage--
                }
            } catch (e: Exception) {
                Log.e("ProfileUserPost", "Error loading more posts", e)
                currentPage --
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    private val _pagerIndexMap = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val pagerIndexMap: StateFlow<Map<Int, Int>> = _pagerIndexMap.asStateFlow()

    fun saveVideoState(postId: Int, mediaIndex: Int) {
        val currentMap = _pagerIndexMap.value
        val currentIndex = currentMap[postId]
        if(currentIndex != mediaIndex) {
            _pagerIndexMap.value = _pagerIndexMap.value.toMutableMap().apply {
                put(postId, mediaIndex)
            }
        }
    }

    //    fun setIndex(postId: Int, index: Int) {
//        _pagerIndexMap.value[postId] = index
//    }
    fun getIndex(postId: Int): Int {
        return _pagerIndexMap.value[postId] ?: 0
    }

    fun toggleLike(postId: Int) {
        viewModelScope.launch {
            try {
                updatePostLikeLocal(postId)

                val response = feedApi.toggleLike(postId.toString())

                if (response.success) {
                    _getFeed.value = _getFeed.value.map { post ->
                        if (post.post_id == postId) {
                            post.copy(
                                like_count = response.likeCount,
                                isLiked = response.isLiked
                            )
                        } else {
                            post
                        }
                    }
                }
            } catch (e: Exception) {
                updatePostLikeLocal(postId)
                Log.e("FeedViewModel", "Error toggling like", e)
            }
        }
    }

    private fun updatePostLikeLocal(postId: Int) {
        _getFeed.value = _getFeed.value.map { post ->
            if (post.post_id == postId) {
                post.copy(
                    isLiked = !post.isLiked,
                    like_count = if (post.isLiked) {
                        post.like_count - 1
                    } else {
                        post.like_count + 1
                    }
                )
            } else {
                post
            }
        }
    }

    private fun handleLikeUpdate(message: WebSocketMessage) {
        message.postId?.let { postId ->
            message.likeCount?.let { likeCount ->
                _getFeed.value = _getFeed.value.map { post ->
                    if(post.post_id.toString() == postId) {
                        post.copy(like_count = likeCount)
                    } else {
                        post
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        wsManager.disconnect()

        playerCache.values.forEach { it.release() }
        playerCache.clear()
        playBackPositions.clear()
        thumbnailCache.clear()
        _getFeed.value = emptyList()
    }



}