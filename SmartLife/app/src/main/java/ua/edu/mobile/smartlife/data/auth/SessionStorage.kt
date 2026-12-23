package ua.edu.mobile.smartlife.data.auth

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(
    name = "smart_life_session"
)

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val rememberMe: Boolean,
    val localUserId: Long? = null
)

@Singleton
class SessionStorage @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tokenCipher: TokenCipher
) {

    @Volatile
    private var currentSession: UserSession? = null

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val LOCAL_USER_ID = stringPreferencesKey("local_user_id")
    }

    val rememberMe: Flow<Boolean> = context.sessionDataStore.data.map {
        it[Keys.REMEMBER_ME] ?: false
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        rememberMe: Boolean
    ) {
        currentSession = UserSession(
            accessToken = accessToken,
            refreshToken = refreshToken,
            rememberMe = rememberMe
        )

        context.sessionDataStore.edit { preferences ->
            preferences[Keys.REMEMBER_ME] = rememberMe
            preferences.remove(Keys.LOCAL_USER_ID)

            if (rememberMe) {
                preferences[Keys.ACCESS_TOKEN] = tokenCipher.encrypt(accessToken)
                preferences[Keys.REFRESH_TOKEN] = tokenCipher.encrypt(refreshToken)
            } else {
                preferences.remove(Keys.ACCESS_TOKEN)
                preferences.remove(Keys.REFRESH_TOKEN)
            }
        }
    }

    suspend fun saveLocalSession(
        userId: Long,
        rememberMe: Boolean
    ) {
        currentSession = UserSession(
            accessToken = "",
            refreshToken = "",
            rememberMe = rememberMe,
            localUserId = userId
        )

        context.sessionDataStore.edit { preferences ->
            preferences[Keys.REMEMBER_ME] = rememberMe
            preferences.remove(Keys.ACCESS_TOKEN)
            preferences.remove(Keys.REFRESH_TOKEN)

            if (rememberMe) {
                preferences[Keys.LOCAL_USER_ID] =
                    tokenCipher.encrypt(userId.toString())
            } else {
                preferences.remove(Keys.LOCAL_USER_ID)
            }
        }
    }

    suspend fun getSession(): UserSession? {
        currentSession?.let {
            return it
        }

        val preferences = context.sessionDataStore.data.first()

        if (preferences[Keys.REMEMBER_ME] != true) {
            return null
        }

        val encryptedLocalUserId = preferences[Keys.LOCAL_USER_ID]

        if (encryptedLocalUserId != null) {
            val userId = tokenCipher.decrypt(encryptedLocalUserId).toLongOrNull()
                ?: return null

            return UserSession(
                accessToken = "",
                refreshToken = "",
                rememberMe = true,
                localUserId = userId
            ).also {
                currentSession = it
            }
        }

        val encryptedAccessToken = preferences[Keys.ACCESS_TOKEN]
            ?: return null

        val encryptedRefreshToken = preferences[Keys.REFRESH_TOKEN]
            ?: return null

        return UserSession(
            accessToken = tokenCipher.decrypt(encryptedAccessToken),
            refreshToken = tokenCipher.decrypt(encryptedRefreshToken),
            rememberMe = true
        ).also {
            currentSession = it
        }
    }

    suspend fun clearSession() {
        currentSession = null

        context.sessionDataStore.edit { preferences ->
            preferences.remove(Keys.ACCESS_TOKEN)
            preferences.remove(Keys.REFRESH_TOKEN)
            preferences.remove(Keys.LOCAL_USER_ID)
            preferences[Keys.REMEMBER_ME] = false
        }
    }
}