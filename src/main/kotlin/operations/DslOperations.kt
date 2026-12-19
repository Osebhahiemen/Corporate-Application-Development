package operations

import models.Clients
import models.Products
import models.Orders
import models.OrderItems

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

import java.math.BigDecimal

object DslOperations {

    fun run() {
        transaction {

            // CREATE
            println("\n--- CREATE CLIENT ---")

            val newClient = Clients.insert {
                it[name] = "John Smith"
                it[email] = "john@company.com"
                it[company] = "Tech Solutions"
            }

            val clientId = newClient[Clients.id].value

            println("Client created with ID: $clientId")


            // READ
            println("\n--- READ CLIENT ---")

            val client = Clients
                .selectAll()
                .where { Clients.id eq clientId }
                .single()

            println("Name: ${client[Clients.name]}")
            println("Email: ${client[Clients.email]}")
            println("Company: ${client[Clients.company]}")


            // UPDATE
            println("\n--- UPDATE CLIENT ---")

            Clients.update({ Clients.id eq clientId }) {
                it[name] = "John Williams"
            }

            println("Client updated successfully!")


            // DELETE
            println("\n--- DELETE CLIENT ---")

            Clients.deleteWhere {
                Clients.id eq clientId
            }

            println("Client deleted successfully!")
        }
    }

    fun runProductCrud() {
        transaction {

            // CREATE
            println("\n--- CREATE PRODUCT ---")

            val productId = Products.insert {
                it[name] = "Dell Laptop"
                it[price] = java.math.BigDecimal("1200.00")
                it[stock] = 15
            }[Products.id].value

            println("Product created with ID: $productId")

            // READ
            println("\n--- READ PRODUCT ---")

            val product = Products
                .selectAll()
                .where { Products.id eq productId }
                .single()

            println("Name: ${product[Products.name]}")
            println("Price: ${product[Products.price]}")
            println("Stock: ${product[Products.stock]}")

            // UPDATE
            println("\n--- UPDATE PRODUCT ---")

            Products.update({ Products.id eq productId }) {
                it[price] = java.math.BigDecimal("1100.00")
                it[stock] = 12
            }

            println("Product updated successfully!")

            // DELETE
            println("\n--- DELETE PRODUCT ---")

            Products.deleteWhere {
                Products.id eq productId
            }

            println("Product deleted successfully!")
        }
    }

    fun runCompleteOrderWorkflow() {
        transaction {

            // 1. CREATE CLIENT
            val clientId = Clients.insert {
                it[name] = "Michael Johnson"
                it[email] = "michael${System.currentTimeMillis()}@company.com"
                it[company] = "Global Technologies"
            }[Clients.id].value

            println("Client created: $clientId")


            // 2. CREATE PRODUCTS
            val laptopId = Products.insert {
                it[name] = "Dell Laptop"
                it[price] = BigDecimal("1200.00")
                it[stock] = 10
            }[Products.id].value

            val mouseId = Products.insert {
                it[name] = "Wireless Mouse"
                it[price] = BigDecimal("25.00")
                it[stock] = 50
            }[Products.id].value

            println("Products created")


            // 3. CREATE ORDER FOR CLIENT
            val orderId = Orders.insert {
                it[client] = clientId
                it[orderDate] = System.currentTimeMillis()
                it[status] = "PENDING"
            }[Orders.id].value

            println("Order created: $orderId")


            // 4. CONNECT PRODUCTS TO ORDER
            OrderItems.insert {
                it[order] = orderId
                it[product] = laptopId
                it[quantity] = 1
                it[unitPrice] = BigDecimal("1200.00")
            }

            OrderItems.insert {
                it[order] = orderId
                it[product] = mouseId
                it[quantity] = 2
                it[unitPrice] = BigDecimal("25.00")
            }

            println("Products added to order")


            // 5. READ COMPLETE ORDER
            println("\n--- ORDER DETAILS ---")

            val client = Clients
                .selectAll()
                .where { Clients.id eq clientId }
                .single()

            println("Customer: ${client[Clients.name]}")
            println("Company: ${client[Clients.company]}")
            println("Order ID: $orderId")

            val items = OrderItems
                .selectAll()
                .where { OrderItems.order eq orderId }

            var total = BigDecimal.ZERO

            for (item in items) {
                val product = Products
                    .selectAll()
                    .where { Products.id eq item[OrderItems.product] }
                    .single()

                val subtotal = item[OrderItems.unitPrice]
                    .multiply(BigDecimal(item[OrderItems.quantity].toString()))

                total = total.add(subtotal)

                println(
                    "${product[Products.name]} x ${item[OrderItems.quantity]} = $subtotal"
                )
            }

            println("Order total: $total")


            // 6. UPDATE ORDER STATUS
            Orders.update({ Orders.id eq orderId }) {
                it[status] = "COMPLETED"
            }

            println("Order status updated to COMPLETED")
        }
    }
}
