package com.storecart.android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_users")
data class LocalUserEntity(
    @PrimaryKey val username: String,
    val passwordHash: String,
    val email: String = "",
    val phone: String = "",
    val fullName: String = "",
    val imagePath: String = ""
)
