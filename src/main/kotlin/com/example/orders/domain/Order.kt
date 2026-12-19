
package com.example.orders.domain

import java.math.BigDecimal

enum class OrderStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}

data class Order(
    val id: Int,
    val customerId: Int,
    val items: List<OrderItem>,
    val status: OrderStatus = OrderStatus.PENDING
) {

    fun totalAmount(): BigDecimal =
        items.fold(BigDecimal.ZERO) { total, item ->
            total.add(item.subtotal())
        }

    fun confirm(): Order {
        require(items.isNotEmpty()) {
            "Cannot confirm an empty order"
        }

        require(status == OrderStatus.PENDING) {
            "Only pending orders can be confirmed"
        }

        return copy(status = OrderStatus.CONFIRMED)
    }

    fun cancel(): Order {
        require(status != OrderStatus.CANCELLED) {
            "Order is already cancelled"
        }

        require(status != OrderStatus.COMPLETED) {
            "Completed orders cannot be cancelled"
        }

        return copy(status = OrderStatus.CANCELLED)
    }
}
