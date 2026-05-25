package com.portosdev.intercomerce.data.mapper

import com.portosdev.intercomerce.data.local.entity.ProductEntity
import com.portosdev.intercomerce.data.remote.dto.ProductDto
import com.portosdev.intercomerce.domain.model.Product
import java.math.BigDecimal

fun ProductDto.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    price = BigDecimal.valueOf(price),
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    brand = brand,
    category = category,
    thumbnail = thumbnail,
    images = images
)

fun ProductDto.toEntity(cachedAtMillis: Long = System.currentTimeMillis()): ProductEntity = ProductEntity(
    id = id,
    title = title,
    description = description,
    price = price,
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    brand = brand,
    category = category,
    thumbnail = thumbnail,
    images = images,
    cachedAtMillis = cachedAtMillis
)

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    price = BigDecimal.valueOf(price),
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    brand = brand,
    category = category,
    thumbnail = thumbnail,
    images = images
)
