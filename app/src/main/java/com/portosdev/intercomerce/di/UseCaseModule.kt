package com.portosdev.intercomerce.di

import com.portosdev.intercomerce.domain.usecase.cart.AddProductToCartUseCase
import com.portosdev.intercomerce.domain.usecase.cart.CalculateCartTotalsUseCase
import com.portosdev.intercomerce.domain.usecase.cart.CartUseCases
import com.portosdev.intercomerce.domain.usecase.cart.ClearCartUseCase
import com.portosdev.intercomerce.domain.usecase.cart.DecrementCartItemUseCase
import com.portosdev.intercomerce.domain.usecase.cart.IncrementCartItemUseCase
import com.portosdev.intercomerce.domain.usecase.cart.ObserveCartItemsCountUseCase
import com.portosdev.intercomerce.domain.usecase.cart.ObserveCartItemsUseCase
import com.portosdev.intercomerce.domain.usecase.cart.RemoveCartItemUseCase
import com.portosdev.intercomerce.domain.usecase.product.GetProductByIdUseCase
import com.portosdev.intercomerce.domain.usecase.product.GetProductsUseCase
import com.portosdev.intercomerce.domain.usecase.product.ProductUseCases
import com.portosdev.intercomerce.domain.usecase.product.SearchProductsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideProductUseCases(
        getProductsUseCase: GetProductsUseCase,
        searchProductsUseCase: SearchProductsUseCase,
        getProductByIdUseCase: GetProductByIdUseCase
    ): ProductUseCases = ProductUseCases(
        getProducts = getProductsUseCase,
        searchProducts = searchProductsUseCase,
        getProductById = getProductByIdUseCase
    )

    @Provides
    fun provideCartUseCases(
        observeCartItemsUseCase: ObserveCartItemsUseCase,
        observeCartItemsCountUseCase: ObserveCartItemsCountUseCase,
        addProductToCartUseCase: AddProductToCartUseCase,
        incrementCartItemUseCase: IncrementCartItemUseCase,
        decrementCartItemUseCase: DecrementCartItemUseCase,
        removeCartItemUseCase: RemoveCartItemUseCase,
        clearCartUseCase: ClearCartUseCase,
        calculateCartTotalsUseCase: CalculateCartTotalsUseCase
    ): CartUseCases = CartUseCases(
        observeCartItems = observeCartItemsUseCase,
        observeCartItemsCount = observeCartItemsCountUseCase,
        addProductToCart = addProductToCartUseCase,
        incrementCartItem = incrementCartItemUseCase,
        decrementCartItem = decrementCartItemUseCase,
        removeCartItem = removeCartItemUseCase,
        clearCart = clearCartUseCase,
        calculateCartTotals = calculateCartTotalsUseCase
    )
}
