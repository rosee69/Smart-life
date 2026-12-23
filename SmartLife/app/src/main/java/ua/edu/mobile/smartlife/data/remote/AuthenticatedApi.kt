package ua.edu.mobile.smartlife.data.remote

import retrofit2.http.GET

interface AuthenticatedApi {

    @GET("auth/me")
    suspend fun getCurrentUser(): AuthUserDto
}