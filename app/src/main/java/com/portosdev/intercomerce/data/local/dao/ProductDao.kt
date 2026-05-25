package com.portosdev.intercomerce.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.portosdev.intercomerce.data.local.entity.ProductEntity

@Dao
interface ProductDao {
    @Upsert
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Upsert
    suspend fun upsertProduct(product: ProductEntity)

    @Query("SELECT * FROM products ORDER BY id ASC LIMIT :limit OFFSET :skip")
    suspend fun getProducts(limit: Int, skip: Int): List<ProductEntity>

    @Query(
        """
        SELECT * FROM products
        WHERE title LIKE '%' || :query || '%'
           OR description LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
           OR brand LIKE '%' || :query || '%'
        ORDER BY id ASC
        LIMIT :limit OFFSET :skip
        """
    )
    suspend fun searchProducts(query: String, limit: Int, skip: Int): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): ProductEntity?

    @Query("DELETE FROM products")
    suspend fun clearProducts()
}
