package com.example.chumm.features.feed.data

import com.example.chumm.features.feed.data.DTO.GetPostResponse
import com.example.chumm.features.feed.data.DTO.likeResponse
import retrofit2.Response
import retrofit2.http.*

interface FeedApi {

    @GET("api-feed/posts")
    suspend fun getFeed(
        @Query("page") page: Int = 0,
        @Query("limit") limit: Int = 13,
    ): Response<List<GetPostResponse>>

    @GET("api-feed/posts/{postId}")
    suspend fun getPosts(
        @Path("postId") postId: Int
    ): GetPostResponse

    @POST("api-feed/posts/{postId}/like")
    suspend fun toggleLike(
        @Path("postId") postId: String
    ): likeResponse

}

