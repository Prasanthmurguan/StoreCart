package com.storecart.android.data.mapper

import com.storecart.android.data.remote.ProductCategoryDto
import com.storecart.android.data.remote.ProductDto
import com.storecart.android.domain.model.Product
import com.storecart.android.domain.model.ProductCategory

fun ProductDto.toDomain() = Product(
    id = id,
    title = title,
    description = description,
    category = category,
    price = price,
    rating = rating,
    stock = stock,
    thumbnail = thumbnail,
    images = images,
    discountPercentage = discountPercentage,
    reviews = reviews.map {
        com.storecart.android.domain.model.ProductReview(
            rating = it.rating,
            comment = it.comment,
            date = it.date,
            reviewerName = it.reviewerName
        )
    }
)

fun ProductCategoryDto.toDomain() = ProductCategory(slug = slug, name = name)
