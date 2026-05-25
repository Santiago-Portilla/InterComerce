package com.portosdev.intercomerce.domain.usecase.cart

import com.google.common.truth.Truth.assertThat
import com.portosdev.intercomerce.domain.fixture.TestDataFactory.cartItem
import org.junit.Test

class CalculateCartTotalsUseCaseTest {

    private val useCase = CalculateCartTotalsUseCase()

    @Test
    fun `when cart is empty then returns empty totals`() {
        val result = useCase(emptyList())

        assertThat(result.subtotal).isEqualTo(0.0)
        assertThat(result.discount).isEqualTo(0.0)
        assertThat(result.tax).isEqualTo(0.0)
        assertThat(result.total).isEqualTo(0.0)
        assertThat(result.itemsCount).isEqualTo(0)
    }

    @Test
    fun `when cart has items then calculates subtotal discount tax and total`() {
        val items = listOf(
            cartItem(productId = 1, price = 100.0, discountPercentage = 10.0, quantity = 2),
            cartItem(productId = 2, price = 50.0, discountPercentage = 0.0, quantity = 1)
        )

        val result = useCase(items)

        assertThat(result.subtotal).isWithin(0.001).of(250.0)
        assertThat(result.discount).isWithin(0.001).of(20.0)
        assertThat(result.tax).isWithin(0.001).of(43.7)
        assertThat(result.total).isWithin(0.001).of(273.7)
        assertThat(result.itemsCount).isEqualTo(3)
    }

    @Test
    fun `when discount is greater than one hundred then clamps discount to one hundred`() {
        val items = listOf(
            cartItem(productId = 1, price = 100.0, discountPercentage = 150.0, quantity = 1)
        )

        val result = useCase(items)

        assertThat(result.subtotal).isWithin(0.001).of(100.0)
        assertThat(result.discount).isWithin(0.001).of(100.0)
        assertThat(result.tax).isWithin(0.001).of(0.0)
        assertThat(result.total).isWithin(0.001).of(0.0)
        assertThat(result.itemsCount).isEqualTo(1)
    }

    @Test
    fun `when discount is negative then clamps discount to zero`() {
        val items = listOf(
            cartItem(productId = 1, price = 100.0, discountPercentage = -25.0, quantity = 1)
        )

        val result = useCase(items)

        assertThat(result.subtotal).isWithin(0.001).of(100.0)
        assertThat(result.discount).isWithin(0.001).of(0.0)
        assertThat(result.tax).isWithin(0.001).of(19.0)
        assertThat(result.total).isWithin(0.001).of(119.0)
        assertThat(result.itemsCount).isEqualTo(1)
    }
}
