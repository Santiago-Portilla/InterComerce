package com.portosdev.intercomerce.domain.usecase.cart

import com.portosdev.intercomerce.domain.model.CartItem
import com.portosdev.intercomerce.domain.model.CartTotals
import javax.inject.Inject

class CalculateCartTotalsUseCase @Inject constructor() {

    operator fun invoke(items: List<CartItem>): CartTotals {
        if (items.isEmpty()) return CartTotals.Empty

        val subtotal = items.sumOf { item -> item.price * item.quantity }
        val discount = items.sumOf { item ->
            val safeDiscount = item.discountPercentage.coerceIn(0.0, 100.0)
            item.price * (safeDiscount / 100.0) * item.quantity
        }
        val taxableAmount = (subtotal - discount).coerceAtLeast(0.0)
        val tax = taxableAmount * TAX_RATE
        val total = taxableAmount + tax
        val itemsCount = items.sumOf { it.quantity }

        return CartTotals(
            subtotal = subtotal,
            discount = discount,
            tax = tax,
            total = total,
            itemsCount = itemsCount
        )
    }

    companion object {
        const val TAX_RATE = 0.19
    }
}
