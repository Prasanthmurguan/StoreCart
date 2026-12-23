package com.storecart.android.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.storecart.android.data.local.CartDao
import com.storecart.android.data.local.LocalUserDao
import com.storecart.android.data.local.OrderDao
import com.storecart.android.data.local.StoreCartDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StoreCartDatabase =
        Room.databaseBuilder(context, StoreCartDatabase::class.java, "storecart.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()

    @Provides
    fun provideCartDao(database: StoreCartDatabase): CartDao = database.cartDao()

    @Provides
    fun provideLocalUserDao(database: StoreCartDatabase): LocalUserDao = database.localUserDao()

    @Provides
    fun provideOrderDao(database: StoreCartDatabase): OrderDao = database.orderDao()

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("CREATE TABLE IF NOT EXISTS local_users (username TEXT NOT NULL PRIMARY KEY, passwordHash TEXT NOT NULL, email TEXT NOT NULL, phone TEXT NOT NULL, fullName TEXT NOT NULL, imagePath TEXT NOT NULL)")
        }
    }
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("CREATE TABLE IF NOT EXISTS orders (orderId TEXT NOT NULL PRIMARY KEY, username TEXT NOT NULL, createdAt INTEGER NOT NULL, address TEXT NOT NULL, itemsJson TEXT NOT NULL, subtotal REAL NOT NULL, status TEXT NOT NULL)")
        }
    }
}
