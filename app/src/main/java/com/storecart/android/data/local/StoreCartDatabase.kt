package com.storecart.android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CartItemEntity::class, LocalUserEntity::class, OrderEntity::class], version = 3, exportSchema = false)
abstract class StoreCartDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun localUserDao(): LocalUserDao
    abstract fun orderDao(): OrderDao
}
