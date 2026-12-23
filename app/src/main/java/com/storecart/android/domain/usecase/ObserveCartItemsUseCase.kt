package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.repository.CartRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCartItemsUseCase @Inject constructor(private val repository: CartRepository) {
    operator fun invoke(): Flow<List<CartItem>> = repository.observeItems()
}
