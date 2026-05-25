package com.portosdev.intercomerce.data.repository

import com.portosdev.intercomerce.data.local.dao.CartDao
import com.portosdev.intercomerce.data.mapper.toCartItemEntity
import com.portosdev.intercomerce.data.mapper.toDomain
import com.portosdev.intercomerce.domain.model.CartItem
import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {

    override fun observeCartItems(): Flow<List<CartItem>> {
        return cartDao.observeCartItems().map { items ->
            items.map { it.toDomain() }
        }
    }

    override fun observeCartItemsCount(): Flow<Int> = cartDao.observeCartItemsCount()

    override suspend fun addProduct(product: Product) {
        val currentItem = cartDao.getCartItemByProductId(product.id)
        if (currentItem == null) {
            cartDao.upsertCartItem(product.toCartItemEntity())
        } else if (currentItem.quantity < currentItem.stock) {
            cartDao.incrementQuantity(product.id)
        }
    }

    override suspend fun incrementQuantity(productId: Int) {
        val currentItem = cartDao.getCartItemByProductId(productId) ?: return
        if (currentItem.quantity < currentItem.stock) {
            cartDao.incrementQuantity(productId)
        }
    }

    override suspend fun decrementQuantity(productId: Int) {
        val currentItem = cartDao.getCartItemByProductId(productId) ?: return
        if (currentItem.quantity <= 1) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.decrementQuantity(productId)
        }
    }

    override suspend fun removeProduct(productId: Int) {
        cartDao.deleteCartItem(productId)
    }

    override suspend fun clearCart() {
        cartDao.clearCart()
    }
}
