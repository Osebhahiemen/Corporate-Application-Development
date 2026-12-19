
package operations

import models.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.math.BigDecimal

object DaoOperations {

    fun runCompleteDaoCrud() {
        transaction {

            println("\n========== DAO API ==========")

            // 1. CREATE CLIENT
            println("\n--- CREATE CLIENT ---")

            val client = Client.new {
                name = "David Johnson"
                email = "david${System.currentTimeMillis()}@company.com"
                company = "Global Enterprises"
            }

            println("Client created: ${client.name}")


            // 2. CREATE PRODUCTS
            println("\n--- CREATE PRODUCTS ---")

            val laptop = Product.new {
                name = "HP Laptop"
                price = BigDecimal("1000.00")
                stock = 20
            }

            val keyboard = Product.new {
                name = "Mechanical Keyboard"
                price = BigDecimal("80.00")
                stock = 30
            }

            println("Products created")


            // 3. CREATE ORDER
            println("\n--- CREATE ORDER ---")

            val order = Order.new {
                this.client = client
                orderDate = System.currentTimeMillis()
                status = "PENDING"
            }

            println("Order created: ${order.id.value}")


            // 4. CREATE ORDER ITEMS
            println("\n--- CREATE ORDER ITEMS ---")

            val laptopItem = OrderItem.new {
                this.order = order
                product = laptop
                quantity = 1
                unitPrice = laptop.price
            }

            val keyboardItem = OrderItem.new {
                this.order = order
                product = keyboard
                quantity = 2
                unitPrice = keyboard.price
            }

            println("Order items created")


            // 5. READ CLIENT
            println("\n--- READ CLIENT ---")

            println("Name: ${client.name}")
            println("Email: ${client.email}")
            println("Company: ${client.company}")


            // 6. READ PRODUCTS
            println("\n--- READ PRODUCTS ---")

            println("${laptop.name}: ${laptop.price}")
            println("${keyboard.name}: ${keyboard.price}")


            // 7. READ ORDER AND RELATIONSHIPS
            println("\n--- READ ORDER ---")

            println("Order ID: ${order.id.value}")
            println("Customer: ${order.client.name}")
            println("Status: ${order.status}")

            var total = BigDecimal.ZERO

            for (item in order.items) {
                val subtotal = item.unitPrice.multiply(
                    BigDecimal(item.quantity)
                )

                total = total.add(subtotal)

                println(
                    "${item.product.name} x ${item.quantity} = $subtotal"
                )
            }

            println("Order total: $total")


            // 8. UPDATE CLIENT
            println("\n--- UPDATE CLIENT ---")

            client.company = "Global Technology Group"

            println("Updated company: ${client.company}")


            // 9. UPDATE PRODUCT
            println("\n--- UPDATE PRODUCT ---")

            laptop.price = BigDecimal("950.00")
            laptop.stock = 18

            println("Updated laptop price: ${laptop.price}")
            println("Updated laptop stock: ${laptop.stock}")


            // 10. UPDATE ORDER
            println("\n--- UPDATE ORDER ---")

            order.status = "COMPLETED"

            println("Updated order status: ${order.status}")


            // 11. DELETE ORDER ITEMS
            println("\n--- DELETE ORDER ITEMS ---")

            laptopItem.delete()
            keyboardItem.delete()

            println("Order items deleted")


            // 12. DELETE ORDER
            println("\n--- DELETE ORDER ---")

            order.delete()

            println("Order deleted")


            // 13. DELETE PRODUCTS
            println("\n--- DELETE PRODUCTS ---")

            laptop.delete()
            keyboard.delete()

            println("Products deleted")


            // 14. DELETE CLIENT
            println("\n--- DELETE CLIENT ---")

            client.delete()

            println("Client deleted")

            println("\nDAO CRUD workflow completed successfully!")
        }
    }
}
