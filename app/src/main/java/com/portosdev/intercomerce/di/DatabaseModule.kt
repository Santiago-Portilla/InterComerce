package com.portosdev.intercomerce.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.portosdev.intercomerce.data.local.dao.CartDao
import com.portosdev.intercomerce.data.local.dao.ProductDao
import com.portosdev.intercomerce.data.local.database.InterCommerceDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "intercommerce.db"

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cart_items (
                    productId INTEGER NOT NULL PRIMARY KEY,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    price REAL NOT NULL,
                    discountPercentage REAL NOT NULL,
                    rating REAL NOT NULL,
                    stock INTEGER NOT NULL,
                    brand TEXT,
                    category TEXT NOT NULL,
                    thumbnail TEXT NOT NULL,
                    quantity INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideInterCommerceDatabase(
        @ApplicationContext context: Context
    ): InterCommerceDatabase = Room.databaseBuilder(
        context,
        InterCommerceDatabase::class.java,
        DATABASE_NAME
    ).addMigrations(MIGRATION_1_2)
        .build()

    @Provides
    @Singleton
    fun provideProductDao(
        database: InterCommerceDatabase
    ): ProductDao = database.productDao()

    @Provides
    @Singleton
    fun provideCartDao(
        database: InterCommerceDatabase
    ): CartDao = database.cartDao()
}
