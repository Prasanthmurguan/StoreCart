package com.storecart.android.domain.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val stock: Int,
    val thumbnail: String,
    val images: List<String>,
    val discountPercentage: Double = 0.0,
    val reviews: List<ProductReview> = emptyList()
)

data class ProductReview(
    val rating: Int,
    val comment: String,
    val date: String,
    val reviewerName: String
)

data class ProductCategory(
    val slug: String,
    val name: String
)
