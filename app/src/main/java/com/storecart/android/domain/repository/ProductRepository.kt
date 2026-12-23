package com.storecart.android.domain.repository

import com.storecart.android.domain.model.Product
import com.storecart.android.domain.model.ProductCategory

interface ProductRepository {
    suspend fun getProductById(id: Int): Product
    suspend fun getProducts(limit: Int = 20, skip: Int = 0): List<Product>
    suspend fun getProductCategories(): List<ProductCategory>
    suspend fun getProductsByCategory(category: String, limit: Int = 20, skip: Int = 0): List<Product>
    suspend fun searchProducts(query: String, limit: Int = 20, skip: Int = 0): List<Product>
}
