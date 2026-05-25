package com.portosdev.intercomerce.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
object CatalogDestination

@Serializable
object CartDestination

@Serializable
data class ProductDetailDestination(
    val productId: Int
)
