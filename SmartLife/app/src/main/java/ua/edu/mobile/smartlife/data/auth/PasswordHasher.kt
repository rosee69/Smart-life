package ua.edu.mobile.smartlife.data.auth

import android.util.Base64
import javax.inject.Inject
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PasswordHasher @Inject constructor() {

    fun hashPassword(password: String): Pair<String, String> {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val hash = generateHash(password, salt)

        return Base64.encodeToString(hash, Base64.NO_WRAP) to
                Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun verifyPassword(
        password: String,
        storedHash: String,
        storedSalt: String
    ): Boolean {
        val salt = Base64.decode(storedSalt, Base64.NO_WRAP)
        val expectedHash = Base64.decode(storedHash, Base64.NO_WRAP)
        val actualHash = generateHash(password, salt)

        return java.security.MessageDigest.isEqual(expectedHash, actualHash)
    }

    private fun generateHash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 210_000, 256)
        return SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded
            .also { spec.clearPassword() }
    }
}