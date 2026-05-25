package com.portosdev.intercomerce.presentation.screen.cart

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.portosdev.intercomerce.domain.model.CartItem
import java.text.NumberFormat
import java.util.Locale

private val InterOrange = Color(0xFFFF6B00)
private val InterOrangeDark = Color(0xFFE85F00)
private val InterOrangeSoft = Color(0xFFFFEFE5)
private val Slate50 = Color(0xFFF8FAFC)
private val Slate100 = Color(0xFFF1F5F9)
private val Slate200 = Color(0xFFE2E8F0)
private val Slate400 = Color(0xFF94A3B8)
private val Slate500 = Color(0xFF64748B)
private val Slate700 = Color(0xFF334155)
private val Slate800 = Color(0xFF1E293B)
private val Green500 = Color(0xFF22C55E)

@Composable
fun CartRoute(
    viewModel: CartViewModel,
    onBackClick: () -> Unit,
    onContinueShoppingClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        val message = uiState.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.consumeError()
    }

    CartScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onContinueShoppingClick = onContinueShoppingClick,
        onIncrement = viewModel::incrementItem,
        onDecrement = viewModel::decrementItem,
        onRemove = viewModel::removeItem,
        onClearCart = viewModel::clearCart
    )
}

@Composable
private fun CartScreen(
    uiState: CartUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onContinueShoppingClick: () -> Unit,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onClearCart: () -> Unit
) {
    BackHandler(onBack = onBackClick)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            CartHeader(
                itemsCount = uiState.totals.itemsCount,
                onBackClick = onBackClick,
                onClearCart = onClearCart,
                canClear = uiState.items.isNotEmpty()
            )

            when {
                uiState.isLoading -> CartLoadingState()
                uiState.items.isEmpty() -> EmptyCartState(onContinueShoppingClick)
                else -> CartContent(
                    uiState = uiState,
                    onIncrement = onIncrement,
                    onDecrement = onDecrement,
                    onRemove = onRemove
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun CartHeader(
    itemsCount: Int,
    onBackClick: () -> Unit,
    onClearCart: () -> Unit,
    canClear: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(InterOrange)
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(30.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            if (canClear) {
                Button(
                    onClick = onClearCart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = InterOrange
                    ),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(text = "Vaciar", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Carrito de compras",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "$itemsCount producto${if (itemsCount == 1) "" else "s"} seleccionado${if (itemsCount == 1) "" else "s"}",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CartContent(
    uiState: CartUiState,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onRemove: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(
            items = uiState.items,
            key = { item -> item.productId }
        ) { item ->
            CartItemCard(
                item = item,
                onIncrement = { onIncrement(item.productId) },
                onDecrement = { onDecrement(item.productId) },
                onRemove = { onRemove(item.productId) }
            )
        }

        item {
            CartSummaryCard(uiState = uiState)
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CartItemImage(
                imageUrl = item.thumbnail,
                title = item.title
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    color = Slate800,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.category.replaceFirstChar { it.uppercase() },
                    color = Slate500,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formatMoney(item.price),
                    color = InterOrange,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantityButton(
                        icon = Icons.Default.Remove,
                        contentDescription = "Disminuir",
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDecrement()
                        }
                    )
                    Text(
                        text = item.quantity.toString(),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = Slate800,
                        fontWeight = FontWeight.ExtraBold
                    )
                    QuantityButton(
                        icon = Icons.Default.Add,
                        contentDescription = "Aumentar",
                        enabled = item.quantity < item.stock,
                        onClick = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onIncrement()
                        }
                    )
                }
            }

            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Eliminar",
                    tint = Slate400
                )
            }
        }
    }
}

@Composable
private fun CartItemImage(
    imageUrl: String,
    title: String
) {
    val normalizedUrl = imageUrl.trim()

    Box(
        modifier = Modifier
            .size(86.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Slate100),
        contentAlignment = Alignment.Center
    ) {
        if (normalizedUrl.isBlank()) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier.size(30.dp)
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
            contentDescription = title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Slate100),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = InterOrange,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            error = {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = Slate400,
                    modifier = Modifier.size(30.dp)
                )
            },
            success = {
                SubcomposeAsyncImageContent()
            }
        )
    }
}

@Composable
private fun QuantityButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (enabled) InterOrangeSoft else Slate100)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) InterOrange else Slate400,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CartSummaryCard(uiState: CartUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 24.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Resumen de compra",
                color = Slate800,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(16.dp))

            SummaryRow(label = "Subtotal", value = formatMoney(uiState.totals.subtotal))
            SummaryRow(label = "Descuentos", value = "- ${formatMoney(uiState.totals.discount)}", valueColor = Green500)
            SummaryRow(label = "IVA 19%", value = formatMoney(uiState.totals.tax))

            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Slate200)
            )
            Spacer(modifier = Modifier.height(12.dp))

            SummaryRow(
                label = "Total",
                value = formatMoney(uiState.totals.total),
                labelColor = Slate800,
                valueColor = InterOrange,
                isStrong = true
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InterOrangeDark),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "Finalizar compra",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    labelColor: Color = Slate500,
    valueColor: Color = Slate700,
    isStrong: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = if (isStrong) 18.sp else 14.sp,
            fontWeight = if (isStrong) FontWeight.ExtraBold else FontWeight.Medium
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = if (isStrong) 20.sp else 14.sp,
            fontWeight = if (isStrong) FontWeight.ExtraBold else FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyCartState(onContinueShoppingClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(InterOrangeSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingBag,
                contentDescription = null,
                tint = InterOrange,
                modifier = Modifier.size(52.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Tu carrito está vacío",
            color = Slate800,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Agrega productos del catálogo para mantenerlos guardados incluso al cerrar la aplicación.",
            color = Slate500,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onContinueShoppingClick,
            colors = ButtonDefaults.buttonColors(containerColor = InterOrange),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
        ) {
            Text(text = "Seguir comprando", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun CartLoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = InterOrange)
    }
}

private fun formatMoney(value: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(value)
}
