package com.storecart.android.domain.repository

import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.model.Order
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun observeOrders(username: String): Flow<List<Order>>
    suspend fun findOrder(username: String, orderId: String): Order?
    suspend fun placeOrder(username: String, address: String, items: List<CartItem>, subtotal: Double): Order
}
