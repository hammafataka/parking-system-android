package dev.mfataka.parkingsystem.api

import dev.mfataka.parkingsystem.api.token.TokenStore

object ApiClients {
    private const val BASE_URL = "http://10.0.2.2:8080"

    lateinit var authApi: AuthApi
        private set
    lateinit var parkingApi: ParkingApi
        private set

    fun init(tokenStore: TokenStore) {
        HttpClientProvider.init(tokenStore)


        val retrofit = RetrofitProvider.create(BASE_URL)
        authApi = retrofit.create(AuthApi::class.java)
        HttpClientProvider.setAuthApi(authApi)
        parkingApi = retrofit.create(ParkingApi::class.java)
    }
}