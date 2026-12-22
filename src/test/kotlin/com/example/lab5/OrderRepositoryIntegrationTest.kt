
package com.example.lab5

import com.example.lab5.domain.Order
import com.example.lab5.domain.OrderItem
import com.example.lab5.domain.OptimisticLockException
import com.example.lab5.infrastructure.ExposedOrderRepository
import models.Clients
import models.Products
import models.Lab5Orders
import models.Lab5OrderItems
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.Assertions.*
import java.math.BigDecimal

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OrderRepositoryIntegrationTest {

    private lateinit var repository: ExposedOrderRepository
    private var clientId = 0
    private var productId = 0

    @BeforeAll
    fun setupDatabase() {
        TestDatabaseFactory.createSchema()
        repository = ExposedOrderRepository(TestDatabaseFactory.database)
    }

    @BeforeEach
    fun prepareFixtures() {

        transaction(TestDatabaseFactory.database) {
            exec(
                """
                TRUNCATE TABLE
                    lab5_order_items,
                    lab5_orders,
                    products,
                    clients
                RESTART IDENTITY CASCADE
                """.trimIndent()
            )

            clientId = (Clients.insert {
                it[name] = "Test Client"
                it[email] = "test@example.com"
                it[company] = "Test Company"
            } get Clients.id).value

            productId = (Products.insert {
                it[name] = "Test Product"
                it[price] = BigDecimal("25.00")
                it[stock] = 100
            } get Products.id).value

        }
    }

    @Test
    fun `should create and retrieve an order with items`() {

        val order = Order(
            clientId = clientId,
            orderDate = System.currentTimeMillis(),
            items = listOf(
                OrderItem(
                    productId = productId,
                    quantity = 2,
                    unitPrice = BigDecimal("25.00")
                )
            )
        )

        val created = repository.create(order)
        val retrieved = repository.findWithItems(created.id!!)

        assertNotNull(retrieved)
        assertEquals(created.id, retrieved!!.id)
        assertEquals(1, retrieved.items.size)
        assertEquals(2, retrieved.items[0].quantity)
        assertEquals(BigDecimal("25.00"), retrieved.items[0].unitPrice)
    }

    @Test
    fun `should rollback order when product does not exist`() {

        val order = Order(
            clientId = clientId,
            orderDate = System.currentTimeMillis(),
            items = listOf(
                OrderItem(
                    productId = 999999,
                    quantity = 1,
                    unitPrice = BigDecimal("25.00")
                )
            )
        )

        assertThrows(Exception::class.java) {
            repository.create(order)
        }

        val orderCount = transaction(TestDatabaseFactory.database) {
            Lab5Orders.selectAll().count()
        }

        assertEquals(0, orderCount)
    }

    @Test
    fun `should reject stale optimistic locking update`() {

        val order = Order(
            clientId = clientId,
            orderDate = System.currentTimeMillis(),
            items = listOf(
                OrderItem(
                    productId = productId,
                    quantity = 1,
                    unitPrice = BigDecimal("25.00")
                )
            )
        )

        val created = repository.create(order)
        val orderId = created.id!!

        // First update succeeds with version 0.
        assertTrue(
            repository.updateStatus(orderId, "CONFIRMED", 0)
        )

        // Second update uses stale version 0 and must fail.
        assertThrows(OptimisticLockException::class.java) {
            repository.updateStatus(orderId, "CANCELLED", 0)
        }

        val updated = repository.findWithItems(orderId)

        assertEquals("CONFIRMED", updated!!.status)
        assertEquals(1, updated.version)
    }
}
