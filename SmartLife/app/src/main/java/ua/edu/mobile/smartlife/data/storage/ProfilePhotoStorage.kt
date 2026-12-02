package ua.edu.mobile.smartlife.data.storage

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfilePhotoStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun savePhoto(uri: Uri): String = withContext(Dispatchers.IO) {
        val photoDirectory = File(context.filesDir, "profile_photos")

        if (!photoDirectory.exists()) {
            photoDirectory.mkdirs()
        }

        val mimeType = context.contentResolver.getType(uri)

        val extension = when (mimeType) {
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            "image/gif" -> ".gif"
            else -> ".jpg"
        }

        val photoFile = File(
            photoDirectory,
            "profile_${UUID.randomUUID()}$extension"
        )

        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Не вдалося відкрити зображення")

            inputStream.use { input ->
                FileOutputStream(photoFile).use { output ->
                    input.copyTo(output)
                }
            }

            photoFile.absolutePath
        } catch (exception: Exception) {
            photoFile.delete()
            throw exception
        }
    }

    suspend fun deletePhoto(path: String?) = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) {
            return@withContext
        }

        val photoFile = File(path)
        val photoDirectory = File(context.filesDir, "profile_photos")

        // Дозволяємо видаляти лише файли з каталогу фотографій профілю.
        if (photoFile.parentFile?.canonicalFile == photoDirectory.canonicalFile) {
            photoFile.delete()
        }
    }
}