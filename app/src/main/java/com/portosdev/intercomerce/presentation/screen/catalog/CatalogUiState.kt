package com.portosdev.intercomerce.presentation.screen.catalog

import com.portosdev.intercomerce.domain.model.Product

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val isInitialLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val endReached: Boolean = false,
    val cartItemsCount: Int = 0
)
