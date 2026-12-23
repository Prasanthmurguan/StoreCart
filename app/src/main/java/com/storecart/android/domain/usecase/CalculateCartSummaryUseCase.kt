package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.model.CartSummary
import javax.inject.Inject

class CalculateCartSummaryUseCase @Inject constructor() {
    operator fun invoke(items: List<CartItem>) = CartSummary(
        subtotal = items.sumOf { it.unitPrice * it.quantity },
        itemCount = items.sumOf { it.quantity }
    )
}
