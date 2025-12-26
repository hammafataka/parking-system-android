package dev.mfataka.parkingsystem.api.token

import dev.mfataka.parkingsystem.api.AuthApi
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class AuthHeaderAuthenticator(
    private val tokenStore: TokenStore,
    private val authApiProvider: () -> AuthApi
) : Authenticator {


    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            return null
        }
        if (response.request.header("authorization") != null) return null

        val refreshResp = runBlocking { authApiProvider().refresh() }
        if (!refreshResp.isSuccessful) {
            return null
        }

        val token = refreshResp.body()?.token ?: return null
        tokenStore.saveAccessToken(token)

        return response.request.newBuilder()
            .header("authorization", "Bearer $token")
            .build()

    }


    private fun responseCount(response: Response): Int {
        var res: Response? = response
        var count = 1
        while (res?.priorResponse != null) {
            count++
            res = res.priorResponse
        }
        return count
    }


}