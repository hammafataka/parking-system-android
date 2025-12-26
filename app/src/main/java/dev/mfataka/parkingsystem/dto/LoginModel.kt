package dev.mfataka.parkingsystem.dto

data class LoginRequest(
    val userName: String,
    val password: String
)

data class LoginResponse(val token: String, val expiresIn: Long)
data class UserResponse(val name: String, val reservedSlot: String, val role: String)