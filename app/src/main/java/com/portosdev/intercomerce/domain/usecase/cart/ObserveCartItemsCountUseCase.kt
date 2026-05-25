package com.portosdev.intercomerce.domain.usecase.cart

import com.portosdev.intercomerce.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCartItemsCountUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    operator fun invoke(): Flow<Int> = cartRepository.observeCartItemsCount()
}
