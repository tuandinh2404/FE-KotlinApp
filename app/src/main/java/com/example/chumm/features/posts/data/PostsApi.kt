package com.example.chumm.features.posts.data

import com.example.chumm.features.posts.data.DTO.PostResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*
import okhttp3.RequestBody

interface PostsApi {
    @Multipart
    @POST("api-feed/posts")
    suspend fun CreatePost(
        @Part("context") context: RequestBody,
        @Part media: List<MultipartBody.Part>
    ) : Response<PostResponse>

}