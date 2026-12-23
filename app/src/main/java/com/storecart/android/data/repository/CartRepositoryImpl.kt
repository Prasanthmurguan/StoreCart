package com.storecart.android.data.repository

import com.storecart.android.data.local.CartDao
import com.storecart.android.data.mapper.toDomain
import com.storecart.android.data.mapper.toEntity
import com.storecart.android.domain.model.CartItem
import com.storecart.android.domain.repository.CartRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepositoryImpl @Inject constructor(private val dao: CartDao) : CartRepository {
    override fun observeItems(): Flow<List<CartItem>> = dao.observeItems().map { items -> items.map { it.toDomain() } }

    override suspend fun getItem(productId: Int): CartItem? = dao.getItem(productId)?.toDomain()

    override suspend fun save(item: CartItem) = dao.save(item.toEntity())

    override suspend fun remove(productId: Int) = dao.remove(productId)

    override suspend fun clear() = dao.clear()
}
