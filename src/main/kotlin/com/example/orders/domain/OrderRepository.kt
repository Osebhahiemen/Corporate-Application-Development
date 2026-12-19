
package com.example.orders.domain

interface OrderRepository {

    fun save(order: Order): Order

    fun findById(id: Int): Order?

    fun findPendingOrders(): List<Order>
}
