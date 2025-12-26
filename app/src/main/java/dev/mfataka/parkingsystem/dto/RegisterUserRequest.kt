package dev.mfataka.parkingsystem.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class RegisterUserRequest(
    val name: String,
    val reservedSlot: String,
    @param:JsonProperty("userName")
    val userName: String,
    val password: String
)