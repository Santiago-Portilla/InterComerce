package com.portosdev.intercomerce.presentation.screen.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.intercomerce.domain.model.Product
import com.portosdev.intercomerce.domain.usecase.product.GetProductsUseCase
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
class CatalogViewModel @Inject constructor(
    private val productUseCases: ProductUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private var currentSkip = GetProductsUseCase.FIRST_PAGE_SKIP
    private var searchJob: Job? = null

    init {
        loadInitialCatalog()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { currentState ->
            currentState.copy(searchQuery = query)
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadInitialCatalog()
        }
    }

    fun loadInitialCatalog() {
        currentSkip = GetProductsUseCase.FIRST_PAGE_SKIP
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isInitialLoading = true,
                    isLoadingMore = false,
                    errorMessage = null,
                    endReached = false
                )
            }

            val query = _uiState.value.searchQuery.trim()
            val result = if (query.isBlank()) {
                productUseCases.getProducts(limit = PAGE_SIZE, skip = currentSkip)
            } else {
                productUseCases.searchProducts(query = query, limit = PAGE_SIZE, skip = currentSkip)
            }

            result.fold(
                onSuccess = { products ->
                    currentSkip += products.size
                    _uiState.update { currentState ->
                        currentState.copy(
                            products = products,
                            isInitialLoading = false,
                            errorMessage = null,
                            endReached = products.size < PAGE_SIZE
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            products = emptyList(),
                            isInitialLoading = false,
                            errorMessage = throwable.localizedMessage ?: DEFAULT_ERROR_MESSAGE,
                            endReached = true
                        )
                    }
                }
            )
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isInitialLoading || state.isLoadingMore || state.endReached) return

        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isLoadingMore = true, errorMessage = null)
            }

            val query = _uiState.value.searchQuery.trim()
            val result = if (query.isBlank()) {
                productUseCases.getProducts(limit = PAGE_SIZE, skip = currentSkip)
            } else {
                productUseCases.searchProducts(query = query, limit = PAGE_SIZE, skip = currentSkip)
            }

            result.fold(
                onSuccess = { newProducts ->
                    currentSkip += newProducts.size
                    _uiState.update { currentState ->
                        val mergedProducts = mergeProducts(
                            current = currentState.products,
                            incoming = newProducts
                        )
                        currentState.copy(
                            products = mergedProducts,
                            isLoadingMore = false,
                            errorMessage = null,
                            endReached = newProducts.size < PAGE_SIZE
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoadingMore = false,
                            errorMessage = throwable.localizedMessage ?: DEFAULT_ERROR_MESSAGE
                        )
                    }
                }
            )
        }
    }

    fun onAddToCart(product: Product) {
        _uiState.update { currentState ->
            currentState.copy(cartItemsCount = currentState.cartItemsCount + 1)
        }
    }

    fun consumeError() {
        _uiState.update { currentState ->
            currentState.copy(errorMessage = null)
        }
    }

    private fun mergeProducts(current: List<Product>, incoming: List<Product>): List<Product> {
        return (current + incoming).distinctBy { it.id }
    }

    companion object {
        private const val PAGE_SIZE = 10
        private const val SEARCH_DEBOUNCE_MS = 450L
        private const val DEFAULT_ERROR_MESSAGE = "No fue posible cargar el catálogo."
    }
}
