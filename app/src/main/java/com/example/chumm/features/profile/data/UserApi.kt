package com.example.chumm.features.profile.data

import com.example.chumm.features.profile.data.DTO.FollowResponse
import com.example.chumm.features.profile.data.DTO.statusFollow
import kotlinx.serialization.SerialName
import retrofit2.Response
import retrofit2.http.*

interface UserApi {

    @GET("api-user/getusers/{uid}")
    suspend fun getUsers(
        @Path("uid") uid: String
    ): Response<UserProfile>

    @GET("api-feed/posts/{userId}/user-post")
    suspend fun getPostUsers(
        @Path("userId") userId: Int,
        @Query("page") page: Int = 0,
        @Query("limit") limit: Int = 20,
        ): Response<List<GetUserPosts>>

    @PUT("api-user/updateprofile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<UserProfile>

    @POST("api-follow/follow/{userId}")
    suspend fun followUser(
        @Path("userId") userId: Int
    ): Response<FollowResponse>

    @GET("api-follow/relationship-status/{userId}")
    suspend fun relationshipStatus(
        @Path("userId") userId: Int
    ): Response<statusFollow>

    @DELETE("api-follow/unfollow/{userId}")
    suspend fun unfollowUser(
        @Path("userId") userId: Int
    ): Response<FollowResponse>
}


data class UserProfile(
    val id: Int,
    val email: String,
    val firstname: String,
    val uid: String,
    val profileimage: String?,
    val bio: String?,
    val followers_id: Int,
    val following_id: Int,
    val is_following: Boolean?
)


data class GetUserPosts(
    val post_id: Int,
    val context: String,
    val like_count: Int,
    val comment_count: Int,
    val createat: String,
    val user_id: Int,
    val uid: String,
    val profileimage: String?,
    val firstname: String,
    val media: List<GetUserPostsItem>,

    @SerialName("is_liked")
    val isLiked: Boolean
)

data class GetUserPostsItem (
    val id: Int,
    val url: String,
    val type: String,
    val position: Int,
    val width: Int?,
    val height: Int?
)

data class updateProfileImage(
    val profileimage: String
)


data class UpdateProfileRequest(
    val firstname: String?,
    val uid: String?,
    val bio: String?,
    val profileimage: String?
)


