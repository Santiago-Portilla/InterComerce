package com.portosdev.intercomerce.presentation.screen.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.portosdev.intercomerce.domain.model.Product
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val InterOrange = Color(0xFFFF6B00)
private val InterOrangeDark = Color(0xFFE85F00)
private val InterGreen = Color(0xFF22C55E)
private val Slate50 = Color(0xFFF8FAFC)
private val Slate100 = Color(0xFFF1F5F9)
private val Slate200 = Color(0xFFE2E8F0)
private val Slate400 = Color(0xFF94A3B8)
private val Slate500 = Color(0xFF64748B)
private val Slate600 = Color(0xFF475569)
private val Slate700 = Color(0xFF334155)
private val Slate800 = Color(0xFF1E293B)
private val Yellow500 = Color(0xFFEAB308)

@Composable
fun ProductDetailRoute(
    productId: Int,
    cartItemsCount: Int,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit,
    onAddProductToCart: (Product) -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(productId) {
        viewModel.loadProduct(productId)
    }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeError()
    }

    ProductDetailScreen(
        uiState = uiState,
        cartItemsCount = cartItemsCount,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onCartClick = onCartClick,
        onRetry = { viewModel.loadProduct(productId) },
        onAddToCart = { product ->
            viewModel.onAddToCart(product)
            onAddProductToCart(product)
        }
    )
}

@Composable
private fun ProductDetailScreen(
    uiState: ProductDetailUiState,
    cartItemsCount: Int,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit,
    onRetry: () -> Unit,
    onAddToCart: (Product) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        when {
            uiState.isLoading -> ProductDetailLoadingState(
                onBackClick = onBackClick,
                cartItemsCount = cartItemsCount,
                onCartClick = onCartClick
            )

            uiState.product == null -> ProductDetailErrorState(
                message = uiState.errorMessage ?: "Producto no disponible.",
                onBackClick = onBackClick,
                onRetry = onRetry
            )

            else -> ProductDetailContent(
                product = uiState.product,
                isAdded = uiState.isAdded,
                cartItemsCount = cartItemsCount,
                onBackClick = onBackClick,
                onCartClick = onCartClick,
                onAddToCart = onAddToCart
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Composable
private fun ProductDetailContent(
    product: Product,
    isAdded: Boolean,
    cartItemsCount: Int,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit,
    onAddToCart: (Product) -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.42f)
                    .background(Slate100)
                    .padding(horizontal = 32.dp, vertical = 44.dp),
                contentAlignment = Alignment.Center
            ) {
                ProductHeroImage(product = product)
            }

            ProductInfoCard(
                product = product,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.58f),
                isAdded = isAdded,
                onAddToCart = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAddToCart(product)
                }
            )
        }

        DetailTopBar(
            cartItemsCount = cartItemsCount,
            onBackClick = onBackClick,
            onCartClick = onCartClick,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun DetailTopBar(
    cartItemsCount: Int,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FloatingCircleButton(
            onClick = onBackClick,
            contentDescription = "Volver"
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null,
                tint = Slate800
            )
        }

        BadgedBox(
            badge = {
                if (cartItemsCount > 0) {
                    Badge(
                        containerColor = InterOrange,
                        contentColor = Color.White
                    ) {
                        Text(text = cartItemsCount.toString(), fontWeight = FontWeight.Bold)
                    }
                }
            }
        ) {
            FloatingCircleButton(
                onClick = onCartClick,
                contentDescription = "Abrir carrito"
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = null,
                    tint = Slate800,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun FloatingCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(44.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.92f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun ProductHeroImage(product: Product) {
    val imageUrl = product.images.firstOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: product.thumbnail

    val normalizedUrl = imageUrl.trim()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (normalizedUrl.isBlank()) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier.size(58.dp)
            )
            return@Box
        }

        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(normalizedUrl)
                .crossfade(true)
                .diskCacheKey(normalizedUrl)
                .memoryCacheKey(normalizedUrl)
                .build(),
            contentDescription = product.title,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 20.dp),
            contentScale = ContentScale.Fit,
            loading = {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Slate200),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = InterOrange, strokeWidth = 3.dp)
                }
            },
            error = {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = Slate400,
                    modifier = Modifier.size(58.dp)
                )
            },
            success = {
                SubcomposeAsyncImageContent()
            }
        )
    }
}

@Composable
private fun ProductInfoCard(
    product: Product,
    modifier: Modifier = Modifier,
    isAdded: Boolean,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 24.dp, bottom = 22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = product.title,
                    color = Slate800,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = product.price.toCurrencyText(),
                    color = InterOrange,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 23.sp,
                    lineHeight = 28.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RatingChip(rating = product.rating)
                StockChip(stock = product.stock)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProductMetadataChip(text = product.category.replaceFirstChar { it.uppercase() })
                product.brand?.takeIf { it.isNotBlank() }?.let { brand ->
                    ProductMetadataChip(text = brand)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Descripción del producto",
                color = Slate800,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.description,
                color = Slate500,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (product.discountPercentage > 0.0) {
                DiscountBanner(discountPercentage = product.discountPercentage)
                Spacer(modifier = Modifier.height(18.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onAddToCart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAdded) InterGreen else InterOrange,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Icon(
                    imageVector = if (isAdded) Icons.Filled.Check else Icons.Filled.ShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(23.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isAdded) "¡Agregado!" else "Agregar al carrito",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
            }
        }
    }
}

@Composable
private fun RatingChip(rating: Double) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(Slate100)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = Yellow500,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = String.format(Locale.US, "%.1f", rating),
            color = Slate700,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun StockChip(stock: Int) {
    val stockColor = if (stock > 10) Color(0xFF16A34A) else InterOrangeDark
    Text(
        text = "Stock: $stock uds",
        color = stockColor,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(Slate100)
            .padding(horizontal = 9.dp, vertical = 7.dp)
    )
}

@Composable
private fun ProductMetadataChip(text: String) {
    Text(
        text = text,
        color = Slate600,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Slate50)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    )
}

@Composable
private fun DiscountBanner(discountPercentage: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFF7ED))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Descuento activo",
            color = Slate700,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "-${String.format(Locale.US, "%.1f", discountPercentage)}%",
            color = InterOrange,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun ProductDetailLoadingState(
    onBackClick: () -> Unit,
    cartItemsCount: Int,
    onCartClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = InterOrange, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Cargando detalle...",
                color = Slate500,
                fontWeight = FontWeight.SemiBold
            )
        }

        DetailTopBar(
            cartItemsCount = cartItemsCount,
            onBackClick = onBackClick,
            onCartClick = onCartClick,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun ProductDetailErrorState(
    message: String,
    onBackClick: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .statusBarsPadding()
            .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = InterOrange,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No pudimos cargar el producto",
            color = Slate800,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            color = Slate500,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = InterOrange),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(text = "Reintentar", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(containerColor = Slate800),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(text = "Volver al catálogo", fontWeight = FontWeight.Bold)
        }
    }
}

private fun BigDecimal.toCurrencyText(): String {
    return NumberFormat.getCurrencyInstance(Locale.US).format(this)
}
