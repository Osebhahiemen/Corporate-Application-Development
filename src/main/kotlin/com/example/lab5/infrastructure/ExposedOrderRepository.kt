
package com.example.lab5.infrastructure

import com.example.lab5.domain.Order
import com.example.lab5.domain.OrderItem
import com.example.lab5.domain.OptimisticLockException
import com.example.lab5.repository.OrderRepository
import database.DatabaseFactory
import models.Lab5Orders
import models.Lab5OrderItems
import models.Clients
import models.Products
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.util.UUID
import org.jetbrains.exposed.v1.jdbc.Database

class ExposedOrderRepository(
    private val database: Database = DatabaseFactory.database
) : OrderRepository {


    // 1. Create an order and its items in one transaction
    override fun create(order: Order): Order {

        return transaction(database) {

            val orderId = UUID.randomUUID()

            Lab5Orders.insert {
                it[id] = EntityID(orderId, Lab5Orders)
                it[client] = EntityID(order.clientId, Clients)
                it[orderDate] = order.orderDate
                it[status] = order.status
                it[version] = 0
            }

            order.items.forEach { item ->
                Lab5OrderItems.insert {
                    it[Lab5OrderItems.order] = orderId
                    it[Lab5OrderItems.product] = item.productId
                    it[Lab5OrderItems.quantity] = item.quantity
                    it[Lab5OrderItems.unitPrice] = item.unitPrice
                }
            }

            order.copy(
                id = orderId,
                version = 0
            )
        }
    }

    // 2. Find an order and its items using a JOIN
    override fun findWithItems(orderId: UUID): Order? {

        return transaction(database) {

            val rows = (Lab5Orders innerJoin Lab5OrderItems)
                .selectAll()
                .where {
                    Lab5Orders.id eq EntityID(orderId, Lab5Orders)
                }
                .toList()

            if (rows.isEmpty()) {
                return@transaction null
            }

            val firstRow = rows.first()

            val items = rows.map { row ->
                OrderItem(
                    productId = row[Lab5OrderItems.product].value,
                    quantity = row[Lab5OrderItems.quantity],
                    unitPrice = row[Lab5OrderItems.unitPrice]
                )
            }

            Order(
                id = firstRow[Lab5Orders.id].value,
                clientId = firstRow[Lab5Orders.client].value,
                orderDate = firstRow[Lab5Orders.orderDate],
                status = firstRow[Lab5Orders.status],
                version = firstRow[Lab5Orders.version],
                items = items
            )
        }
    }

    // 3. Update order status using optimistic locking
    override fun updateStatus(
        orderId: UUID,
        newStatus: String,
        expectedVersion: Int
    ): Boolean {

        return transaction(database) {

            val updatedRows = Lab5Orders.update({
                (Lab5Orders.id eq EntityID(orderId, Lab5Orders)) and
                        (Lab5Orders.version eq expectedVersion)
            }) {
                it[status] = newStatus
                it[version] = expectedVersion + 1
            }

            if (updatedRows == 0) {
                throw OptimisticLockException(
                    "Order $orderId was modified by another transaction."
                )
            }

            true
        }
    }

    // 4. Find pending orders older than the specified number of days
    override fun findPendingOlderThan(days: Long): List<Order> {

        require(days >= 0) {
            "Days cannot be negative"
        }

        return transaction(database) {

            val cutoffDate = System.currentTimeMillis() -
                    (days * 24 * 60 * 60 * 1000)

            val orders = Lab5Orders
                .selectAll()
                .where {
                    (Lab5Orders.status eq "PENDING") and
                            (Lab5Orders.orderDate less cutoffDate)
                }
                .toList()

            orders.map { row ->

                val items = Lab5OrderItems
                    .selectAll()
                    .where {
                        Lab5OrderItems.order eq row[Lab5Orders.id]
                    }
                    .map { itemRow ->
                        OrderItem(
                            productId = itemRow[Lab5OrderItems.product].value,
                            quantity = itemRow[Lab5OrderItems.quantity],
                            unitPrice = itemRow[Lab5OrderItems.unitPrice]
                        )
                    }

                Order(
                    id = row[Lab5Orders.id].value,
                    clientId = row[Lab5Orders.client].value,
                    orderDate = row[Lab5Orders.orderDate],
                    status = row[Lab5Orders.status],
                    version = row[Lab5Orders.version],
                    items = items
                )
            }
        }
    }
}
