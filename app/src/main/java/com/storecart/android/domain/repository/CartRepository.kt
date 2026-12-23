package com.storecart.android.domain.repository

import com.storecart.android.domain.model.CartItem
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeItems(): Flow<List<CartItem>>
    suspend fun getItem(productId: Int): CartItem?
    suspend fun save(item: CartItem)
    suspend fun remove(productId: Int)
    suspend fun clear()
}
