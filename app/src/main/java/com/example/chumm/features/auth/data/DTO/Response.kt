package com.example.chumm.features.auth.data.DTO


data class RegisterResponse(
    val message: String,
    val userId:Int? = null
)

data class LoginResponse(
    val message: String,
    val accessToken: String?,
    val refreshToken:String?,
    val user: UserInfo?
)

data class UserInfo(
    val id:Int,
    val email:String,
    val firstName:String,
    val uid:String,
    val profileimage: String?
)

data class LogoutResponse(
    val message: String
)

data class CheckEmailResponse(
    val message: String
)
data class CheckEmailLoginResponse(
    val emailLogin: String
)

data class CheckUidResponse(
    val message: String
)

