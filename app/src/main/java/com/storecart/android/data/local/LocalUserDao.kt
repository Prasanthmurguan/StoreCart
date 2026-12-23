package com.storecart.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LocalUserDao {
    @Query("SELECT * FROM local_users WHERE username = :username COLLATE NOCASE LIMIT 1")
    suspend fun find(username: String): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: LocalUserEntity)

    @Query("UPDATE local_users SET username=:newUsername, fullName=:newUsername, email=:email, phone=:phone, imagePath=:imagePath WHERE username=:username")
    suspend fun updateProfile(username: String, newUsername: String, email: String, phone: String, imagePath: String)
}
