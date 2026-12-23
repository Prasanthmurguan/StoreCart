package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.Product
import com.storecart.android.domain.repository.ProductRepository
import javax.inject.Inject

class SearchProductsUseCase @Inject constructor(private val repository: ProductRepository) {
    suspend operator fun invoke(query: String, limit: Int = 20, skip: Int = 0): List<Product> =
        repository.searchProducts(query, limit, skip)
}
