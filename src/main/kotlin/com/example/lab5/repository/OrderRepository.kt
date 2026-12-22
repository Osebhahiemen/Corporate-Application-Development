
package com.example.lab5.repository

import com.example.lab5.domain.Order
import java.util.UUID

interface OrderRepository {

    fun create(order: Order): Order

    fun findWithItems(orderId: UUID): Order?

    fun updateStatus(
        orderId: UUID,
        newStatus: String,
        expectedVersion: Int
    ): Boolean

    fun findPendingOlderThan(days: Long): List<Order>
}
