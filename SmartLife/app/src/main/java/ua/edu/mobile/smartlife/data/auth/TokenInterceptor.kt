package ua.edu.mobile.smartlife.data.auth

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenInterceptor @Inject constructor(
    private val sessionStorage: SessionStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val session = runBlocking {
            sessionStorage.getSession()
        }

        val request = chain.request().newBuilder().apply {
            session?.let {
                header(
                    "Authorization",
                    "Bearer ${it.accessToken}"
                )
            }
        }.build()

        return chain.proceed(request)
    }
}