package com.portosdev.intercomerce.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.portosdev.intercomerce.presentation.screen.cart.CartRoute
import com.portosdev.intercomerce.presentation.screen.cart.CartViewModel
import com.portosdev.intercomerce.presentation.screen.catalog.CatalogRoute
import com.portosdev.intercomerce.presentation.screen.detail.ProductDetailRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val cartViewModel: CartViewModel = hiltViewModel()
    val cartUiState by cartViewModel.uiState.collectAsStateWithLifecycle()
    val cartItemsCount = cartUiState.totals.itemsCount

    fun navigateToCart() {
        navController.navigate(CartDestination) {
            launchSingleTop = true
        }
    }

    fun navigateToCatalog() {
        navController.navigate(CatalogDestination) {
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = CatalogDestination
    ) {
        composable<CatalogDestination> {
            CatalogRoute(
                cartItemsCount = cartItemsCount,
                onProductClick = { productId ->
                    navController.navigate(ProductDetailDestination(productId = productId))
                },
                onAddProductToCart = cartViewModel::addProduct,
                onCartClick = ::navigateToCart
            )
        }

        composable<ProductDetailDestination> { backStackEntry ->
            val destination = backStackEntry.toRoute<ProductDetailDestination>()
            ProductDetailRoute(
                productId = destination.productId,
                cartItemsCount = cartItemsCount,
                onBackClick = navController::navigateUp,
                onCartClick = ::navigateToCart,
                onAddProductToCart = cartViewModel::addProduct
            )
        }

        composable<CartDestination> {
            CartRoute(
                viewModel = cartViewModel,
                onBackClick = ::navigateToCatalog,
                onContinueShoppingClick = ::navigateToCatalog
            )
        }
    }
}
