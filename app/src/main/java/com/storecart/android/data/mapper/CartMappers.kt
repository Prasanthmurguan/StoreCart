package com.storecart.android.data.mapper

import com.storecart.android.data.local.CartItemEntity
import com.storecart.android.domain.model.CartItem

fun CartItemEntity.toDomain() = CartItem(productId, title, thumbnail, unitPrice, quantity, stock)

fun CartItem.toEntity() = CartItemEntity(productId, title, thumbnail, unitPrice, quantity, stock)
