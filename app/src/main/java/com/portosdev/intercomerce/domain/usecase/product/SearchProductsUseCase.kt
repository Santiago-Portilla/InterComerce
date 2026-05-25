package com.portosdev.intercomerce.domain.usecase.product

import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.repository.ProductRepository
import com.portosdev.intercomerce.domain.util.DomainValidationException
import javax.inject.Inject

class SearchProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(
        query: String,
        limit: Int = DEFAULT_LIMIT,
        skip: Int = FIRST_PAGE_SKIP
    ): Result<List<Product>> {
        val normalizedQuery = query.trim()

        if (normalizedQuery.isBlank()) {
            return Result.success(emptyList())
        }

        if (limit !in MIN_LIMIT..MAX_LIMIT) {
            return Result.failure(
                DomainValidationException("El límite de productos debe estar entre $MIN_LIMIT y $MAX_LIMIT.")
            )
        }

        if (skip < FIRST_PAGE_SKIP) {
            return Result.failure(
                DomainValidationException("El valor de paginación skip no puede ser negativo.")
            )
        }

        return productRepository.searchProducts(
            query = normalizedQuery,
            limit = limit,
            skip = skip
        )
    }

    companion object {
        const val DEFAULT_LIMIT = 10
        const val FIRST_PAGE_SKIP = 0
        private const val MIN_LIMIT = 1
        private const val MAX_LIMIT = 50
    }
}
