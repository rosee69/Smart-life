package ua.edu.mobile.smartlife.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class AuthUserDto(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val gender: String? = null,
    val image: String? = null
)