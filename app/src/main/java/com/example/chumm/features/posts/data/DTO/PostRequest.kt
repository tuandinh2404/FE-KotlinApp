package com.example.chumm.features.posts.data.DTO

data class PostRequest (
    val context: String,
    val media: List<PostItem>
)

data class PostItem (
    val mediaurl: String,
    val mediatype: String,
    val position: Int? = null
)