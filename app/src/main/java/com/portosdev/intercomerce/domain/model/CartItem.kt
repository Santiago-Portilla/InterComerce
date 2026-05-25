package com.portosdev.intercomerce.domain.model

data class CartItem(
    val productId: Int,
    val title: String,
    val description: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val brand: String?,
    val category: String,
    val thumbnail: String,
    val quantity: Int
)
