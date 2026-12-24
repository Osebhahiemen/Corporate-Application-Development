
package com.example.lab5.infrastructure

import com.example.lab5.domain.Order
import com.example.lab5.domain.OrderItem
import com.example.lab5.domain.OrderStatus
import com.example.lab5.domain.OptimisticLockException
import com.example.lab5.repository.OrderRepository
import database.DatabaseFactory
import models.Lab5Orders
import models.Lab5OrderItems
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.util.UUID

class ExposedOrderRepository(
    private val database: Database = DatabaseFactory.database
) : OrderRepository {

    override fun create(order: Order): Order =
        transaction(database) {

            val orderId = UUID.randomUUID()

            Lab5Orders.insert {
                it[id] = EntityID(orderId, Lab5Orders)
                it[client] = order.clientId
                it[orderDate] = order.orderDate
                it[status] = order.status.name
                it[version] = 0
            }

            order.items.forEach { item ->
                Lab5OrderItems.insert {
                    it[Lab5OrderItems.order] = orderId
                    it[Lab5OrderItems.product] = item.productId
                    it[quantity] = item.quantity
                    it[unitPrice] = item.unitPrice
                }
            }

            order.copy(id = orderId, version = 0)
        }

    override fun findWithItems(orderId: UUID): Order? =
        transaction(database) {

            val rows = (Lab5Orders innerJoin Lab5OrderItems)
                .selectAll()
                .where {
                    Lab5Orders.id eq EntityID(orderId, Lab5Orders)
                }
                .toList()

            if (rows.isEmpty()) return@transaction null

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
                status = OrderStatus.valueOf(firstRow[Lab5Orders.status]),
                version = firstRow[Lab5Orders.version],
                items = items
            )
        }

    override fun updateStatus(
        orderId: UUID,
        newStatus: OrderStatus
    ): Boolean =
        transaction(database) {

            val current = Lab5Orders.selectAll()
                .where {
                    Lab5Orders.id eq EntityID(orderId, Lab5Orders)
                }
                .singleOrNull()
                ?: return@transaction false

            val currentVersion = current[Lab5Orders.version]

            val updatedRows = Lab5Orders.update({
                (Lab5Orders.id eq EntityID(orderId, Lab5Orders)) and
                        (Lab5Orders.version eq currentVersion)
            }) {
                it[status] = newStatus.name
                it[version] = currentVersion + 1
            }

            if (updatedRows == 0) {
                throw OptimisticLockException(
                    "Order $orderId was modified by another transaction."
                )
            }

            true
        }

    override fun updateStatus(
        orderId: UUID,
        newStatus: OrderStatus,
        expectedVersion: Int
    ): Boolean =
        transaction(database) {

            val updatedRows = Lab5Orders.update({
                (Lab5Orders.id eq EntityID(orderId, Lab5Orders)) and
                        (Lab5Orders.version eq expectedVersion)
            }) {
                it[status] = newStatus.name
                it[version] = expectedVersion + 1
            }

            if (updatedRows == 0) {
                throw OptimisticLockException(
                    "Order $orderId was modified by another transaction."
                )
            }

            true
        }

    override fun findPendingOlderThan(days: Long): List<Order> {
        require(days >= 0) { "Days cannot be negative" }

        return transaction(database) {

            val cutoffDate =
                System.currentTimeMillis() - days * 24 * 60 * 60 * 1000

            val rows = Lab5Orders.selectAll()
                .where {
                    (Lab5Orders.status eq "PENDING") and
                            (Lab5Orders.orderDate less cutoffDate)
                }
                .toList()

            rows.map { row ->

                val orderId = row[Lab5Orders.id].value

                val items = Lab5OrderItems.selectAll()
                    .where {
                        Lab5OrderItems.order eq orderId
                    }
                    .map { itemRow ->
                        OrderItem(
                            productId = itemRow[Lab5OrderItems.product].value,
                            quantity = itemRow[Lab5OrderItems.quantity],
                            unitPrice = itemRow[Lab5OrderItems.unitPrice]
                        )
                    }

                Order(
                    id = orderId,
                    clientId = row[Lab5Orders.client].value,
                    orderDate = row[Lab5Orders.orderDate],
                    status = OrderStatus.valueOf(row[Lab5Orders.status]),
                    version = row[Lab5Orders.version],
                    items = items
                )
            }
        }
    }
}
