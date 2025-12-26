package dev.mfataka.parkingsystem

import android.app.Application
import dev.mfataka.parkingsystem.api.ApiClients
import dev.mfataka.parkingsystem.api.token.EncryptedTokenStore
import dev.mfataka.parkingsystem.api.token.TokenStore

class ParkingApp : Application() {

    lateinit var tokenStore: TokenStore
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = EncryptedTokenStore(this)

        ApiClients.init(tokenStore)
    }
}