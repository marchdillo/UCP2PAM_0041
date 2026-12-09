package com.example.ucp2ternakku.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String,
    val data: RegisterData? = null
)

data class RegisterData(
    val id: String,
    val username: String,
    val email: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String? = null,
    val user: UserData? = null
)

data class UserData(
    val id: String,
    val username: String
)

data class AuthErrorResponse(
    val message: String? = null
)
