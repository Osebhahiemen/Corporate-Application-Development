
package com.example.lab5.domain

import java.math.BigDecimal
import java.util.UUID

data class OrderItem(
    val productId: Int,
    val quantity: Int,
    val unitPrice: BigDecimal
)

data class Order(
    val id: UUID? = null,
    val clientId: Int,
    val orderDate: Long,
    val status: OrderStatus = OrderStatus.PENDING,
    val version: Int = 0,
    val items: List<OrderItem>
)
