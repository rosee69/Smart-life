package ua.edu.mobile.smartlife.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LocalUserDao {

    @Insert
    suspend fun insert(user: LocalUserEntity): Long

    @Query("SELECT * FROM local_users WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): LocalUserEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM local_users WHERE username = :username)")
    suspend fun usernameExists(username: String): Boolean

    @Query("SELECT * FROM local_users WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): LocalUserEntity?
}