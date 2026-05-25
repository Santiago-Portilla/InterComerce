package com.portosdev.intercomerce.domain.repository

import com.portosdev.intercomerce.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(limit: Int, skip: Int): Result<List<Product>>
    suspend fun searchProducts(query: String, limit: Int, skip: Int): Result<List<Product>>
    suspend fun getProductById(id: Int): Result<Product>
}
