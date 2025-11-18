package com.example.chumm.features.posts.data.DTO

data class PostResponse (
    val success: Boolean,
    val postId: Int
)

data class UploadResponse(
    val url: String
)