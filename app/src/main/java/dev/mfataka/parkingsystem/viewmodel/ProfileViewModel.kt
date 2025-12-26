package dev.mfataka.parkingsystem.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mfataka.parkingsystem.base.Session
import dev.mfataka.parkingsystem.repository.AuthRepository
import dev.mfataka.parkingsystem.state.UiState
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    var authState by mutableStateOf<UiState<Unit>>(UiState.Idle)
        private set

    val isLoggedIn: Boolean
        get() = Session.user != null

    fun login(username: String, password: String) {
        viewModelScope.launch {
            authState = UiState.Loading
            runCatching { repo.login(username, password) }
                .onSuccess { user ->
                    Session.user = user
                    Session.userName = username
                    authState = UiState.Success(Unit)
                }
                .onFailure { e ->
                    authState = UiState.Error(e.message ?: "Login failed")
                }
        }
    }

    fun register(name: String, userName: String, password: String, reservedSlot: String) {
        viewModelScope.launch {
            authState = UiState.Loading
            runCatching {
                repo.register(
                    name = name,
                    userName = userName,
                    password = password,
                    reservedSlot = reservedSlot
                )
            }
                .onSuccess { authState = UiState.Success(Unit) }
                .onFailure { authState = UiState.Error(it.message ?: "Registration failed") }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            Session.user = null
            Session.userName = null
            authState = UiState.Idle
        }
    }

    fun clearState() {
        if (authState is UiState.Error) authState = UiState.Idle
    }

    fun resetAuthState() {
        authState = UiState.Idle
    }
}