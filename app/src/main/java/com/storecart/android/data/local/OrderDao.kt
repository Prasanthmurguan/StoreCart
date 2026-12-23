package com.storecart.android.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(order: OrderEntity): Long

    @Query("SELECT * FROM orders WHERE username = :username ORDER BY createdAt DESC")
    fun observeForUser(username: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE username = :username AND orderId = :orderId LIMIT 1")
    suspend fun find(username: String, orderId: String): OrderEntity?

    @Query("UPDATE orders SET username = :newUsername WHERE username = :username")
    suspend fun renameOwner(username: String, newUsername: String)
}
