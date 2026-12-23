package com.storecart.android.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
    val title: String,
    val thumbnail: String,
    val unitPrice: Double,
    val quantity: Int,
    val stock: Int
)
