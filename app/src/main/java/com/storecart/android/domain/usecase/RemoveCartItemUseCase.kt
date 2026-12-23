package com.storecart.android.domain.usecase

import com.storecart.android.domain.repository.CartRepository
import javax.inject.Inject

class RemoveCartItemUseCase @Inject constructor(private val repository: CartRepository) {
    suspend operator fun invoke(productId: Int) = repository.remove(productId)
}
