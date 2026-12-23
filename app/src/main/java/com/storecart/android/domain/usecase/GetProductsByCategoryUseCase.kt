package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.Product
import com.storecart.android.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductsByCategoryUseCase @Inject constructor(private val repository: ProductRepository) {
    suspend operator fun invoke(category: String, limit: Int = 20, skip: Int = 0): List<Product> =
        repository.getProductsByCategory(category, limit, skip)
}
