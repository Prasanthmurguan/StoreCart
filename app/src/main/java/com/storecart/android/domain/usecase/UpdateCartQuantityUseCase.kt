package com.storecart.android.domain.usecase

import com.storecart.android.domain.repository.CartRepository
import javax.inject.Inject

class UpdateCartQuantityUseCase @Inject constructor(private val repository: CartRepository) {
    suspend operator fun invoke(productId: Int, requestedQuantity: Int) {
        val item = repository.getItem(productId) ?: return
        if (requestedQuantity <= 0) {
            repository.remove(productId)
        } else {
            repository.save(item.copy(quantity = requestedQuantity.coerceAtMost(item.stock)))
        }
    }
}
