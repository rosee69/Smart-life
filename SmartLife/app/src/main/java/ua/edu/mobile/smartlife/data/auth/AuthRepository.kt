package ua.edu.mobile.smartlife.data.auth

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import ua.edu.mobile.smartlife.data.local.LocalUserDao
import ua.edu.mobile.smartlife.data.local.LocalUserEntity
import ua.edu.mobile.smartlife.data.remote.AuthApi
import ua.edu.mobile.smartlife.data.remote.AuthenticatedApi
import ua.edu.mobile.smartlife.data.remote.AuthUserDto
import ua.edu.mobile.smartlife.data.remote.LoginRequest
import ua.edu.mobile.smartlife.data.remote.RefreshTokenRequest
import ua.edu.mobile.smartlife.data.remote.RegisterRequest

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val authenticatedApi: AuthenticatedApi,
    private val sessionStorage: SessionStorage,
    private val localUserDao: LocalUserDao,
    private val passwordHasher: PasswordHasher,
    private val tokenCipher: TokenCipher
) {

    val rememberMe: Flow<Boolean> = sessionStorage.rememberMe

    suspend fun login(
        username: String,
        password: String,
        rememberMe: Boolean
    ) {
        val localUser = localUserDao.getByUsername(username.trim())

        if (localUser != null) {
            val passwordMatches = passwordHasher.verifyPassword(
                password = password,
                storedHash = localUser.passwordHash,
                storedSalt = localUser.salt
            )

            if (!passwordMatches) {
                throw IllegalArgumentException("Неправильний логін або пароль")
            }

            sessionStorage.saveLocalSession(
                userId = localUser.id,
                rememberMe = rememberMe
            )
            return
        }

        val response = authApi.login(
            LoginRequest(
                username = username,
                password = password
            )
        )

        sessionStorage.saveSession(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            rememberMe = rememberMe
        )
    }

    suspend fun register(
        username: String,
        password: String,
        email: String,
        firstName: String,
        lastName: String
    ): AuthUserDto {
        val normalizedUsername = username.trim()

        if (localUserDao.usernameExists(normalizedUsername)) {
            throw IllegalArgumentException("Цей логін уже зайнятий.")
        }

        val (passwordHash, salt) = passwordHasher.hashPassword(password)

        val userId = localUserDao.insert(
            LocalUserEntity(
                username = normalizedUsername,
                passwordHash = passwordHash,
                salt = salt,
                email = email.trim(),
                firstName = firstName.trim(),
                lastName = lastName.trim()
            )
        )

        return AuthUserDto(
            id = userId.toInt(),
            username = normalizedUsername,
            email = email.trim(),
            firstName = firstName.trim(),
            lastName = lastName.trim()
        )
    }

    suspend fun restoreSession(): UserSession? {
        return sessionStorage.getSession()
    }

    suspend fun refreshSession(): UserSession? {
        val session = sessionStorage.getSession() ?: return null

        if (session.localUserId != null) {
            return session
        }

        val response = authApi.refreshToken(
            RefreshTokenRequest(
                refreshToken = session.refreshToken
            )
        )

        sessionStorage.saveSession(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            rememberMe = session.rememberMe
        )

        return sessionStorage.getSession()
    }

    suspend fun getCurrentUser(): AuthUserDto {
        val session = sessionStorage.getSession()

        if (session?.localUserId != null) {
            val user = localUserDao.getByUsername(
                getLocalUsername(session.localUserId)
            ) ?: throw IllegalStateException("Користувача не знайдено.")

            return AuthUserDto(
                id = user.id.toInt(),
                username = user.username,
                email = user.email,
                firstName = user.firstName,
                lastName = user.lastName
            )
        }

        return authenticatedApi.getCurrentUser()
    }

    private suspend fun getLocalUsername(userId: Long): String {
        return localUserDao.getById(userId)?.username
            ?: throw IllegalStateException("Користувача не знайдено.")
    }

    suspend fun logout() {
        sessionStorage.clearSession()
    }
}