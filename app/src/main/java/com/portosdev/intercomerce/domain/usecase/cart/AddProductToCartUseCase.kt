package com.portosdev.intercomerce.domain.usecase.cart

import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.repository.CartRepository
import javax.inject.Inject

class AddProductToCartUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(product: Product): Result<Unit> = runCatching {
        cartRepository.addProduct(product)
    }
}
