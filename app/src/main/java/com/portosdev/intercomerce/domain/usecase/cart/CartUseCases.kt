package com.portosdev.intercomerce.domain.usecase.cart

data class CartUseCases(
    val observeCartItems: ObserveCartItemsUseCase,
    val observeCartItemsCount: ObserveCartItemsCountUseCase,
    val addProductToCart: AddProductToCartUseCase,
    val incrementCartItem: IncrementCartItemUseCase,
    val decrementCartItem: DecrementCartItemUseCase,
    val removeCartItem: RemoveCartItemUseCase,
    val clearCart: ClearCartUseCase,
    val calculateCartTotals: CalculateCartTotalsUseCase
)
