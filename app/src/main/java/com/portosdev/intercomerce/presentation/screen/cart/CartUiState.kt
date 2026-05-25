package com.portosdev.intercomerce.presentation.screen.cart

import com.portosdev.intercomerce.domain.model.CartItem
import com.portosdev.intercomerce.domain.model.CartTotals

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val totals: CartTotals = CartTotals.Empty,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
