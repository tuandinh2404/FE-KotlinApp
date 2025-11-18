package com.example.chumm.features.feed.data.DTO

import kotlinx.serialization.SerialName

data class GetPostResponse (
    val post_id: Int,
    val context: String,
    val like_count: Int,
    val comment_count: Int,
    val createat: String,
    val user_id: Int,
    val uid: String,
    val profileimage: String?,
    val firstname: String,
    val media: List<GetPostsItem>,

    @SerialName("is_liked")
    val isLiked: Boolean
)

data class GetPostsItem (
    val id: Int,
    val url: String,
    val type: String,
    val position: Int,
    val width: Int?,
    val height: Int?
)

data class WebSocketMessage(
    val type: String,
    val postId: String? = null,
    val likeCount: Int? = null,
    val userId: String? = null,
    val isLiked: Boolean? = null,
)

data class likeResponse(
    val success: Boolean,
    val likeCount: Int,
    val isLiked: Boolean
)