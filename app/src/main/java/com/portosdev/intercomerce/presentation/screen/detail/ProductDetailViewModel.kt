package com.portosdev.intercomerce.presentation.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.usecase.product.ProductUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productUseCases: ProductUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private var currentProductId: Int? = null
    private var addedFeedbackJob: Job? = null

    fun loadProduct(productId: Int) {
        if (currentProductId == productId && _uiState.value.product != null) return
        currentProductId = productId

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, errorMessage = null)
            }

            productUseCases.getProductById(productId).fold(
                onSuccess = { product ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            product = product,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: DEFAULT_ERROR_MESSAGE
                        )
                    }
                }
            )
        }
    }

    fun onAddToCart(product: Product) {
        addedFeedbackJob?.cancel()
        _uiState.update { currentState ->
            currentState.copy(isAdded = true)
        }
        addedFeedbackJob = viewModelScope.launch {
            delay(ADDED_FEEDBACK_MS)
            _uiState.update { currentState ->
                currentState.copy(isAdded = false)
            }
        }
    }

    fun consumeError() {
        _uiState.update { currentState ->
            currentState.copy(errorMessage = null)
        }
    }

    companion object {
        private const val ADDED_FEEDBACK_MS = 1000L
        private const val DEFAULT_ERROR_MESSAGE = "No fue posible cargar el detalle del producto."
    }
}
