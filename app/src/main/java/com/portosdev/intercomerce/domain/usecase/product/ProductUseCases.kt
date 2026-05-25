package com.portosdev.intercomerce.domain.usecase.product

data class ProductUseCases(
    val getProducts: GetProductsUseCase,
    val searchProducts: SearchProductsUseCase,
    val getProductById: GetProductByIdUseCase
)
