
package com.example.orders.infrastructure

import com.example.orders.domain.Order
import com.example.orders.domain.OrderItem
import com.example.orders.domain.OrderRepository
import com.example.orders.domain.OrderStatus
import database.DatabaseFactory
import models.OrderItems
import models.Orders
import models.Products
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import com.example.orders.application.OrderService
import com.example.orders.infrastructure.ExposedOrderRepository

class ExposedOrderRepository : OrderRepository {

    override fun save(order: Order): Order =
        transaction(DatabaseFactory.database) {

            // Create a new order
            if (order.id == 0) {

                val inserted = Orders.insert {
                    it[client] = order.customerId
                    it[orderDate] = System.currentTimeMillis()
                    it[status] = order.status.name
                }

                val savedId = inserted[Orders.id]

                // Save all order items in the same transaction
                order.items.forEach { item ->

                    val productId = Products.selectAll()
                        .where { Products.id eq item.productId }
                        .singleOrNull()
                        ?.get(Products.id)
                        ?: error("Product ${item.productId} does not exist")

                    OrderItems.insert {
                        it[OrderItems.order] = savedId
                        it[OrderItems.product] = productId
                        it[quantity] = item.quantity
                        it[unitPrice] = item.unitPrice
                    }
                }

                order.copy(id = savedId.value)

            } else {

                // Update an existing order's status
                val updated = Orders.update(
                    { Orders.id eq order.id }
                ) {
                    it[status] = order.status.name
                }

                if (updated == 0) {
                    error("Order ${order.id} not found")
                }

                order
            }
        }

    override fun findById(id: Int): Order? =
        transaction(DatabaseFactory.database) {

            val row = Orders.selectAll()
                .where { Orders.id eq id }
                .singleOrNull()
                ?: return@transaction null

            val orderId = row[Orders.id]

            val items = OrderItems.selectAll()
                .where { OrderItems.order eq orderId }
                .map {
                    OrderItem(
                        productId = it[OrderItems.product].value,
                        quantity = it[OrderItems.quantity],
                        unitPrice = it[OrderItems.unitPrice]
                    )
                }

            Order(
                id = orderId.value,
                customerId = row[Orders.client].value,
                items = items,
                status = OrderStatus.valueOf(row[Orders.status])
            )
        }

    override fun findPendingOrders(): List<Order> =
        transaction(DatabaseFactory.database) {

            Orders.selectAll()
                .where { Orders.status eq OrderStatus.PENDING.name }
                .map { row ->

                    val orderId = row[Orders.id]

                    val items = OrderItems.selectAll()
                        .where { OrderItems.order eq orderId }
                        .map {
                            OrderItem(
                                productId = it[OrderItems.product].value,
                                quantity = it[OrderItems.quantity],
                                unitPrice = it[OrderItems.unitPrice]
                            )
                        }

                    Order(
                        id = orderId.value,
                        customerId = row[Orders.client].value,
                        items = items,
                        status = OrderStatus.valueOf(row[Orders.status])
                    )
                }
        }
}
