package com.portosdev.intercomerce.domain.repository

import com.portosdev.intercomerce.domain.model.CartItem
import com.portosdev.intercomerce.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCartItems(): Flow<List<CartItem>>
    fun observeCartItemsCount(): Flow<Int>
    suspend fun addProduct(product: Product)
    suspend fun incrementQuantity(productId: Int)
    suspend fun decrementQuantity(productId: Int)
    suspend fun removeProduct(productId: Int)
    suspend fun clearCart()
}
