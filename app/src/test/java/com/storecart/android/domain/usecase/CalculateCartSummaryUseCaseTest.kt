package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateCartSummaryUseCaseTest {
    private val calculate = CalculateCartSummaryUseCase()

    @Test
    fun emptyCartHasZeroSubtotalAndCount() {
        val summary = calculate(emptyList())

        assertEquals(0.0, summary.subtotal, 0.0)
        assertEquals(0, summary.itemCount)
    }

    @Test
    fun subtotalAndCountIncludeEveryQuantity() {
        val summary = calculate(
            listOf(
                CartItem(1, "Tea", "tea.jpg", 6.50, 2, 8),
                CartItem(2, "Mug", "mug.jpg", 3.25, 1, 5)
            )
        )

        assertEquals(16.25, summary.subtotal, 0.0001)
        assertEquals(3, summary.itemCount)
    }
}
