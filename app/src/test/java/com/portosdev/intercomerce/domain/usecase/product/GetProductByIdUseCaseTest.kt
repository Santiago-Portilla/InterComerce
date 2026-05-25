package com.portosdev.intercomerce.domain.usecase.product

import com.google.common.truth.Truth.assertThat
import com.portosdev.intercomerce.domain.fixture.TestDataFactory.product
import com.portosdev.intercomerce.domain.repository.ProductRepository
import com.portosdev.intercomerce.domain.util.DomainValidationException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetProductByIdUseCaseTest {

    private val repository = mockk<ProductRepository>()
    private val useCase = GetProductByIdUseCase(repository)

    @Test
    fun `when product id is valid then delegates to repository`() = runTest {
        val expectedProduct = product(id = 15)
        coEvery { repository.getProductById(id = 15) } returns Result.success(expectedProduct)

        val result = useCase(productId = 15)

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo(expectedProduct)
        coVerify(exactly = 1) { repository.getProductById(id = 15) }
    }

    @Test
    fun `when product id is zero then returns validation error and does not call repository`() = runTest {
        val result = useCase(productId = 0)

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(DomainValidationException::class.java)
        coVerify(exactly = 0) { repository.getProductById(any()) }
    }
}
