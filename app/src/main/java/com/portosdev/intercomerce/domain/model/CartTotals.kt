package com.portosdev.intercomerce.domain.model

data class CartTotals(
    val subtotal: Double,
    val discount: Double,
    val tax: Double,
    val total: Double,
    val itemsCount: Int
) {
    companion object {
        val Empty = CartTotals(
            subtotal = 0.0,
            discount = 0.0,
            tax = 0.0,
            total = 0.0,
            itemsCount = 0
        )
    }
}
