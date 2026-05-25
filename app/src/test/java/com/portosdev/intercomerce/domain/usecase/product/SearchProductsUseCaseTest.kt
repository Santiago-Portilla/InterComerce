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

class SearchProductsUseCaseTest {

    private val repository = mockk<ProductRepository>()
    private val useCase = SearchProductsUseCase(repository)

    @Test
    fun `when query is blank then returns empty list and does not call repository`() = runTest {
        val result = useCase(query = "   ")

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEmpty()
        coVerify(exactly = 0) { repository.searchProducts(any(), any(), any()) }
    }

    @Test
    fun `when query has extra spaces then trims query before calling repository`() = runTest {
        val expectedProducts = listOf(product(id = 7, title = "Laptop"))
        coEvery {
            repository.searchProducts(query = "laptop", limit = 10, skip = 0)
        } returns Result.success(expectedProducts)

        val result = useCase(query = "  laptop  ", limit = 10, skip = 0)

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo(expectedProducts)
        coVerify(exactly = 1) { repository.searchProducts(query = "laptop", limit = 10, skip = 0) }
    }

    @Test
    fun `when limit is above allowed range then returns validation error`() = runTest {
        val result = useCase(query = "phone", limit = 51, skip = 0)

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(DomainValidationException::class.java)
        coVerify(exactly = 0) { repository.searchProducts(any(), any(), any()) }
    }
}
