package com.portosdev.intercomerce.domain.usecase.cart

import com.portosdev.intercomerce.domain.repository.CartRepository
import javax.inject.Inject

class ClearCartUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    suspend operator fun invoke(): Result<Unit> = runCatching {
        cartRepository.clearCart()
    }
}
