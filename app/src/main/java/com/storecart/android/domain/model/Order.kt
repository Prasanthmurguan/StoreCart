package com.storecart.android.domain.model

data class Order(
    val orderId: String,
    val username: String,
    val createdAt: Long,
    val address: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val status: String
) {
    val quantity: Int get() = items.sumOf { it.quantity }
}
