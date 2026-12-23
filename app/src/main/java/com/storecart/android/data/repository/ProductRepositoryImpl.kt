package com.storecart.android.data.repository

import com.storecart.android.data.mapper.toDomain
import com.storecart.android.data.remote.ProductApiService
import com.storecart.android.domain.model.Product
import com.storecart.android.domain.model.ProductCategory
import com.storecart.android.domain.repository.ProductRepository
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApiService
) : ProductRepository {
    override suspend fun getProductById(id: Int): Product = api.getProductById(id).toDomain()

    override suspend fun getProducts(limit: Int, skip: Int): List<Product> =
        api.getProducts(limit, skip).products.map { it.toDomain() }

    override suspend fun getProductCategories(): List<ProductCategory> =
        api.getProductCategories().map { it.toDomain() }

    override suspend fun getProductsByCategory(category: String, limit: Int, skip: Int): List<Product> =
        api.getProductsByCategory(category, limit, skip).products.map { it.toDomain() }

    override suspend fun searchProducts(query: String, limit: Int, skip: Int): List<Product> =
        api.searchProducts(query, limit, skip).products.map { it.toDomain() }
}
