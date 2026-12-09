package com.example.myapplication.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class UserData(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

@Serializable
data class RegisterResponse(
    val message: String = "",
    val data: UserData? = null
)

@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: UserData? = null
)