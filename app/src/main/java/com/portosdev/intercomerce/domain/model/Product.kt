package com.portosdev.intercomerce.domain.model

import java.math.BigDecimal

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val price: BigDecimal,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val brand: String?,
    val category: String,
    val thumbnail: String,
    val images: List<String>
)
