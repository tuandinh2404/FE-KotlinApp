package com.example.chumm.features.tweet

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chumm.features.tweet.data.GetTweetResponse
import com.example.chumm.features.tweet.data.TweetApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class TweetViewModel @Inject constructor(
    private val tweetApi: TweetApi
): ViewModel() {
    private val _tweetPost = MutableStateFlow<GetTweetResponse?>(null)
    val tweetPost: StateFlow<GetTweetResponse?> = _tweetPost.asStateFlow()

    fun getTweet(postId: Int) {
        viewModelScope.launch {
            try {
                val response = tweetApi.getTweetPost(postId)
                _tweetPost.value = response.body()
            } catch (e: Exception) {
                Log.e("TweetDebu", "Error loading post", e)
            }
        }
    }
}