package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.AddToCartResult
import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.model.Product
import com.storecart.android.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AddToCartUseCaseTest {
    private val repository = FakeCartRepository()
    private val addToCart = AddToCartUseCase(repository)

    @Test
    fun addingExistingProductIncrementsItsQuantity() = runBlocking {
        val product = product(stock = 4)

        assertEquals(AddToCartResult.ADDED, addToCart(product))
        assertEquals(AddToCartResult.ADDED, addToCart(product))
        assertEquals(2, repository.getItem(product.id)?.quantity)
    }

    @Test
    fun addDoesNotExceedAvailableStock() = runBlocking {
        val product = product(stock = 1)
        addToCart(product)

        assertEquals(AddToCartResult.QUANTITY_LIMIT_REACHED, addToCart(product))
        assertEquals(1, repository.getItem(product.id)?.quantity)
    }

    @Test
    fun outOfStockProductIsNotAdded() = runBlocking {
        val product = product(stock = 0)

        assertEquals(AddToCartResult.OUT_OF_STOCK, addToCart(product))
        assertNull(repository.getItem(product.id))
    }

    private fun product(stock: Int) = Product(
        id = 12,
        title = "Canvas tote",
        description = "A tote bag",
        category = "bags",
        price = 12.0,
        rating = 4.5,
        stock = stock,
        thumbnail = "https://example.com/tote.jpg",
        images = emptyList()
    )
}

private class FakeCartRepository : CartRepository {
    private val items = mutableMapOf<Int, CartItem>()

    override fun observeItems(): Flow<List<CartItem>> = emptyFlow()
    override suspend fun getItem(productId: Int): CartItem? = items[productId]
    override suspend fun save(item: CartItem) { items[item.productId] = item }
    override suspend fun remove(productId: Int) { items.remove(productId) }
    override suspend fun clear() { items.clear() }
}
