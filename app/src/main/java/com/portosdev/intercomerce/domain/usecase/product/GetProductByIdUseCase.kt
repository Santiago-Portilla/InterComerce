package com.portosdev.intercomerce.domain.usecase.product

import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.repository.ProductRepository
import com.portosdev.intercomerce.domain.util.DomainValidationException
import javax.inject.Inject

class GetProductByIdUseCase @Inject constructor(
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(productId: Int): Result<Product> {
        if (productId <= 0) {
            return Result.failure(
                DomainValidationException("El id del producto debe ser mayor que cero.")
            )
        }

        return productRepository.getProductById(id = productId)
    }
}
