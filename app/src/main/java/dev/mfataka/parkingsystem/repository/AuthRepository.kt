package dev.mfataka.parkingsystem.repository

import dev.mfataka.parkingsystem.api.ApiClients
import dev.mfataka.parkingsystem.api.AuthApi
import dev.mfataka.parkingsystem.api.HttpClientProvider
import dev.mfataka.parkingsystem.api.ParkingApi
import dev.mfataka.parkingsystem.api.token.TokenStore
import dev.mfataka.parkingsystem.dto.LoginRequest
import dev.mfataka.parkingsystem.dto.RegisterUserRequest
import dev.mfataka.parkingsystem.dto.UserResponse
import retrofit2.Response

class AuthRepository(
    private val authApi: AuthApi = ApiClients.authApi,
    private val parkingApi: ParkingApi = ApiClients.parkingApi,
    private val tokenStore: TokenStore = HttpClientProvider.tokenStore
) {

    suspend fun login(username: String, password: String): UserResponse? {
        val res = authApi.login(LoginRequest(username, password))
        if (!res.isSuccessful) error("failed to log in")

        val body = res.body() ?: error("empty")
        tokenStore.saveAccessToken(body.token)

        return parkingApi.currentUser()
    }
    suspend fun logout(): Response<Unit> {
        return authApi.logout()
    }


    suspend fun register(
        name: String,
        reservedSlot: String,
        userName: String,
        password: String
    ) {
        val register = parkingApi.register(
            RegisterUserRequest(
                name,
                reservedSlot,
                userName,
                password
            )
        )
        if (!register.isOK) throw IllegalStateException(register.resultMessage)

    }

}