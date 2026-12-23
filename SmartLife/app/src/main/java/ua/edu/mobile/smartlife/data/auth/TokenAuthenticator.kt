package ua.edu.mobile.smartlife.data.auth

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import ua.edu.mobile.smartlife.data.remote.AuthApi
import ua.edu.mobile.smartlife.data.remote.RefreshTokenRequest
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionStorage: SessionStorage,
    @Named("auth") private val authRetrofit: Retrofit
) : Authenticator {

    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {
        if (responseCount(response) >= 2) {
            return null
        }

        val session = runBlocking {
            sessionStorage.getSession()
        } ?: return null

        if (session.localUserId != null) {
            return null
        }

        return try {
            val authApi = authRetrofit.create(AuthApi::class.java)

            val refreshed = runBlocking {
                authApi.refreshToken(
                    RefreshTokenRequest(
                        refreshToken = session.refreshToken
                    )
                )
            }

            runBlocking {
                sessionStorage.saveSession(
                    accessToken = refreshed.accessToken,
                    refreshToken = refreshed.refreshToken,
                    rememberMe = session.rememberMe
                )
            }

            response.request.newBuilder()
                .header(
                    "Authorization",
                    "Bearer ${refreshed.accessToken}"
                )
                .build()

        } catch (e: Exception) {
            runBlocking {
                sessionStorage.clearSession()
            }
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var priorResponse = response.priorResponse

        while (priorResponse != null) {
            result++
            priorResponse = priorResponse.priorResponse
        }

        return result
    }
}
