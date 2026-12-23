package com.storecart.android.domain.usecase

import com.storecart.android.domain.model.Product
import com.storecart.android.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductDetailsUseCase @Inject constructor(private val repository: ProductRepository) {
    suspend operator fun invoke(id: Int): Product = repository.getProductById(id)
}
