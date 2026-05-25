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

class GetProductsUseCaseTest {

    private val repository = mockk<ProductRepository>()
    private val useCase = GetProductsUseCase(repository)

    @Test
    fun `when limit and skip are valid then delegates to repository`() = runTest {
        val expectedProducts = listOf(product(id = 1), product(id = 2))
        coEvery { repository.getProducts(limit = 10, skip = 0) } returns Result.success(expectedProducts)

        val result = useCase(limit = 10, skip = 0)

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo(expectedProducts)
        coVerify(exactly = 1) { repository.getProducts(limit = 10, skip = 0) }
    }

    @Test
    fun `when limit is below allowed range then returns validation error and does not call repository`() = runTest {
        val result = useCase(limit = 0, skip = 0)

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(DomainValidationException::class.java)
        coVerify(exactly = 0) { repository.getProducts(any(), any()) }
    }

    @Test
    fun `when skip is negative then returns validation error and does not call repository`() = runTest {
        val result = useCase(limit = 10, skip = -1)

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(DomainValidationException::class.java)
        coVerify(exactly = 0) { repository.getProducts(any(), any()) }
    }
}
