package com.example.chumm.features.tweet.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path


interface  TweetApi {
    @GET("api-feed/posts/{postId}")
    suspend fun getTweetPost(@Path("postId") postId: Int): Response<GetTweetResponse>
}


data class GetTweetResponse (
    val post_id: Int,
    val context: String,
    val like_count: Int,
    val comment_count: Int,
    val createat: String,
    val user_id: Int,
    val uid: String,
    val profileimage: String?,
    val firstname: String,
    val media: List<TweetPost>
)

data class TweetPost (
    val id: Int,
    val url: String,
    val type: String,
    val position: Int,
    val width: Int?,
    val height: Int?
)