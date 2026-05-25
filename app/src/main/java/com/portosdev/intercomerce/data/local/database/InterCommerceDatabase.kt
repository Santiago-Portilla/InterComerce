package com.portosdev.intercomerce.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.portosdev.intercomerce.data.local.converter.StringListConverter
import com.portosdev.intercomerce.data.local.dao.CartDao
import com.portosdev.intercomerce.data.local.dao.ProductDao
import com.portosdev.intercomerce.data.local.entity.CartItemEntity
import com.portosdev.intercomerce.data.local.entity.ProductEntity

@Database(
    entities = [ProductEntity::class, CartItemEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class InterCommerceDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
}
