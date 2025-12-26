package dev.mfataka.parkingsystem.api.token

interface TokenStore {

    fun getAccessToken(): String?
    fun saveAccessToken(token: String)
    fun clear()
}