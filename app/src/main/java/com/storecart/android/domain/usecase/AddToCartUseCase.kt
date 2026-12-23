package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.AddToCartResult
import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.model.Product
import com.storecart.android.domain.repository.CartRepository
import javax.inject.Inject
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AddToCartUseCase @Inject constructor(private val repository: CartRepository) {
    private val mutex = Mutex()

    suspend operator fun invoke(product: Product, requestedQuantity: Int = 1): AddToCartResult = mutex.withLock {
        if (product.stock <= 0) return@withLock AddToCartResult.OUT_OF_STOCK
        val existing = repository.getItem(product.id)
        val newQuantity = (existing?.quantity ?: 0) + requestedQuantity.coerceAtLeast(1)
        if (newQuantity > product.stock) return@withLock AddToCartResult.QUANTITY_LIMIT_REACHED

        repository.save(
            CartItem(
                productId = product.id,
                title = product.title,
                thumbnail = product.thumbnail,
                unitPrice = product.price,
                quantity = newQuantity,
                stock = product.stock
            )
        )
        AddToCartResult.ADDED
    }
}
