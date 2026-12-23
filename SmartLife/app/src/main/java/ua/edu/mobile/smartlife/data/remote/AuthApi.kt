package ua.edu.mobile.smartlife.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): RefreshTokenResponse

    @GET("auth/me")
    suspend fun getCurrentUser(): AuthUserDto

    @POST("users/add")
    suspend fun register(
        @Body request: RegisterRequest
    ): AuthUserDto
}
