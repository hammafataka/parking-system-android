package dev.mfataka.parkingsystem.base

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.mfataka.parkingsystem.dto.UserResponse

object Session {

    var user: UserResponse? by mutableStateOf(null)
    var userName: String? by mutableStateOf(null)
    var preferredGarage: String by mutableStateOf("Garage 1")
    var notificationsEnabled: Boolean by mutableStateOf(true)
}