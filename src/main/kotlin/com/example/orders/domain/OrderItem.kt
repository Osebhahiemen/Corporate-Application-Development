
package com.example.orders.domain

import java.math.BigDecimal

data class OrderItem(
    val productId: Int,
    val quantity: Int,
    val unitPrice: BigDecimal
) {
    init {
        require(quantity > 0) {
            "Quantity must be greater than zero"
        }

        require(unitPrice >= BigDecimal.ZERO) {
            "Unit price cannot be negative"
        }
    }

    fun subtotal(): BigDecimal =
        unitPrice.multiply(BigDecimal(quantity))
}
