package com.portosdev.intercomerce.data.mapper

import com.portosdev.intercomerce.data.local.entity.CartItemEntity
import com.portosdev.intercomerce.domain.model.CartItem
import com.portosdev.intercomerce.domain.model.Product

fun Product.toCartItemEntity(quantity: Int = 1): CartItemEntity = CartItemEntity(
    productId = id,
    title = title,
    description = description,
    price = price.toDouble(),
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    brand = brand,
    category = category,
    thumbnail = thumbnail,
    quantity = quantity.coerceAtLeast(1)
)

fun CartItemEntity.toDomain(): CartItem = CartItem(
    productId = productId,
    title = title,
    description = description,
    price = price,
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    brand = brand,
    category = category,
    thumbnail = thumbnail,
    quantity = quantity.coerceAtLeast(1)
)
