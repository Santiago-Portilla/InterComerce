package com.portosdev.intercomerce.presentation.screen.detail

import com.portosdev.intercomerce.domain.model.Product

data class ProductDetailUiState(
    val product: Product? = null,
    val isLoading: Boolean = true,
    val isAdded: Boolean = false,
    val errorMessage: String? = null
)
