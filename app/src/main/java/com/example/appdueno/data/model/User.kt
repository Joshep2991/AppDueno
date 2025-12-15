package com.example.appdueno.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginResponse(
    @SerializedName("access_token")
    val accessToken: String,
    val user: User? = null
)

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String? = null,
    val photoUrl: String? = null
)

