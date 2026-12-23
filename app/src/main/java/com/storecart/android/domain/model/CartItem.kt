package com.storecart.android.domain.model

data class CartItem(
    val productId: Int,
    val title: String,
    val thumbnail: String,
    val unitPrice: Double,
    val quantity: Int,
    val stock: Int
)

data class CartSummary(
    val subtotal: Double,
    val itemCount: Int
)

enum class AddToCartResult {
    ADDED,
    OUT_OF_STOCK,
    QUANTITY_LIMIT_REACHED
}
