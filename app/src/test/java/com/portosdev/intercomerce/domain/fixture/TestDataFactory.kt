package com.portosdev.intercomerce.domain.fixture

import com.portosdev.intercomerce.domain.model.CartItem
import com.portosdev.intercomerce.domain.model.Product
import java.math.BigDecimal

object TestDataFactory {

    fun product(
        id: Int = 1,
        title: String = "iPhone 15",
        price: BigDecimal = BigDecimal("100.00"),
        discountPercentage: Double = 10.0,
        stock: Int = 8
    ): Product = Product(
        id = id,
        title = title,
        description = "Producto de prueba",
        price = price,
        discountPercentage = discountPercentage,
        rating = 4.5,
        stock = stock,
        brand = "Apple",
        category = "smartphones",
        thumbnail = "https://example.com/product-$id.png",
        images = listOf("https://example.com/product-$id-1.png")
    )

    fun cartItem(
        productId: Int = 1,
        price: Double = 100.0,
        discountPercentage: Double = 10.0,
        quantity: Int = 1
    ): CartItem = CartItem(
        productId = productId,
        title = "Producto $productId",
        description = "Producto de prueba",
        price = price,
        discountPercentage = discountPercentage,
        rating = 4.5,
        stock = 20,
        brand = "Marca",
        category = "categoria",
        thumbnail = "https://example.com/cart-$productId.png",
        quantity = quantity
    )
}
