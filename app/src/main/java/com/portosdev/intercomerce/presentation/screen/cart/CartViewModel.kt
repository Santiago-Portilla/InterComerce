package com.portosdev.intercomerce.presentation.screen.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.usecase.cart.CartUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartUseCases: CartUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        observeCart()
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            cartUseCases.addProductToCart(product)
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun incrementItem(productId: Int) {
        viewModelScope.launch {
            cartUseCases.incrementCartItem(productId)
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun decrementItem(productId: Int) {
        viewModelScope.launch {
            cartUseCases.decrementCartItem(productId)
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun removeItem(productId: Int) {
        viewModelScope.launch {
            cartUseCases.removeCartItem(productId)
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            cartUseCases.clearCart()
                .onFailure { throwable -> showError(throwable) }
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun observeCart() {
        viewModelScope.launch {
            combine(
                cartUseCases.observeCartItems(),
                cartUseCases.observeCartItemsCount()
            ) { items, _ ->
                val totals = cartUseCases.calculateCartTotals(items)
                CartUiState(
                    items = items,
                    totals = totals,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state.copy(errorMessage = _uiState.value.errorMessage)
            }
        }
    }

    private fun showError(throwable: Throwable) {
        _uiState.update { currentState ->
            currentState.copy(
                errorMessage = throwable.localizedMessage ?: DEFAULT_ERROR_MESSAGE
            )
        }
    }

    companion object {
        private const val DEFAULT_ERROR_MESSAGE = "No fue posible actualizar el carrito."
    }
}
