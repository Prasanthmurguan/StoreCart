package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.ProductCategory
import com.storecart.android.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductCategoriesUseCase @Inject constructor(private val repository: ProductRepository) {
    suspend operator fun invoke(): List<ProductCategory> = repository.getProductCategories()
}
