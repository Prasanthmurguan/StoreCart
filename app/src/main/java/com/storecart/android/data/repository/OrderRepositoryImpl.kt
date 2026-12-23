package com.storecart.android.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.storecart.android.data.local.OrderDao
import com.storecart.android.data.local.OrderEntity
import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.model.Order
import com.storecart.android.domain.repository.OrderRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrderRepositoryImpl @Inject constructor(private val dao: OrderDao, private val gson: Gson) : OrderRepository {
    override fun observeOrders(username: String): Flow<List<Order>> = dao.observeForUser(username).map { rows -> rows.map(::toOrder) }
    override suspend fun findOrder(username: String, orderId: String): Order? = dao.find(username, orderId)?.let(::toOrder)

    override suspend fun placeOrder(username: String, address: String, items: List<CartItem>, subtotal: Double): Order {
        require(username.isNotBlank() && address.isNotBlank() && items.isNotEmpty())
        val order = Order("SC-${UUID.randomUUID().toString().take(8).uppercase()}", username, System.currentTimeMillis(), address.trim(), items, subtotal, "Confirmed")
        dao.insert(OrderEntity(order.orderId, username, order.createdAt, order.address, gson.toJson(items), subtotal, order.status))
        return dao.find(username, order.orderId)?.let(::toOrder) ?: order
    }

    private fun toOrder(row: OrderEntity): Order {
        val type = object : TypeToken<List<CartItem>>() {}.type
        return Order(row.orderId, row.username, row.createdAt, row.address, gson.fromJson(row.itemsJson, type) ?: emptyList(), row.subtotal, row.status)
    }
}
