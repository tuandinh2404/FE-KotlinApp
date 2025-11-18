package com.example.chumm.features.profile.data.DTO



data class statusFollow(
    val status: String,
    val is_Following: Boolean,
    val is_Followed: Boolean
)
data class FollowResponse (
    val message: String,
    val status: String,
)