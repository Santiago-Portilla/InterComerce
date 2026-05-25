package com.portosdev.intercomerce.domain.usecase.cart

import com.portosdev.intercomerce.domain.repository.CartRepository
import com.portosdev.intercomerce.domain.util.DomainValidationException
import javax.inject.Inject

class DecrementCartItemUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(productId: Int): Result<Unit> = runCatching {
        if (productId <= 0) throw DomainValidationException("El producto no es válido.")
        cartRepository.decrementQuantity(productId)
    }
}
