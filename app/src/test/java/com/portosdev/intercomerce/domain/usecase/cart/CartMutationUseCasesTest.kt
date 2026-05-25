package com.portosdev.intercomerce.domain.usecase.cart

import com.google.common.truth.Truth.assertThat
import com.portosdev.intercomerce.domain.fixture.TestDataFactory.product
import com.portosdev.intercomerce.domain.repository.CartRepository
import com.portosdev.intercomerce.domain.util.DomainValidationException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CartMutationUseCasesTest {

    private val repository = mockk<CartRepository>()

    @Test
    fun `add product to cart delegates to repository`() = runTest {
        val product = product(id = 3)
        val useCase = AddProductToCartUseCase(repository)
        coEvery { repository.addProduct(product) } returns Unit

        val result = useCase(product)

        assertThat(result.isSuccess).isTrue()
        coVerify(exactly = 1) { repository.addProduct(product) }
    }

    @Test
    fun `increment with invalid product id returns validation error and does not call repository`() = runTest {
        val useCase = IncrementCartItemUseCase(repository)

        val result = useCase(productId = -10)

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(DomainValidationException::class.java)
        coVerify(exactly = 0) { repository.incrementQuantity(any()) }
    }

    @Test
    fun `remove with valid product id delegates to repository`() = runTest {
        val useCase = RemoveCartItemUseCase(repository)
        coEvery { repository.removeProduct(9) } returns Unit

        val result = useCase(productId = 9)

        assertThat(result.isSuccess).isTrue()
        coVerify(exactly = 1) { repository.removeProduct(9) }
    }
}
