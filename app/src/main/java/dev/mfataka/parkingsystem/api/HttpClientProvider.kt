package dev.mfataka.parkingsystem.api

import dev.mfataka.parkingsystem.api.cookie.AuthHeaderInterceptor
import dev.mfataka.parkingsystem.api.cookie.InMemoryCookieJar
import dev.mfataka.parkingsystem.api.token.AuthHeaderAuthenticator
import dev.mfataka.parkingsystem.api.token.TokenStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object HttpClientProvider {
    lateinit var tokenStore: TokenStore
    private val cookieJar = InMemoryCookieJar()

    fun init(tokenStore: TokenStore) {
        this.tokenStore = tokenStore
    }

    private lateinit var authApi: AuthApi


    fun setAuthApi(api: AuthApi) {
        this.authApi = api
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .addInterceptor(logging)
            .addInterceptor(AuthHeaderInterceptor(tokenStore))
            .authenticator(AuthHeaderAuthenticator(tokenStore) { authApi })
            .build()
    }
}