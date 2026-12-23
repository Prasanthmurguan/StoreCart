package com.storecart.android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val username: String,
    val createdAt: Long,
    val address: String,
    val itemsJson: String,
    val subtotal: Double,
    val status: String = "Confirmed"
)
