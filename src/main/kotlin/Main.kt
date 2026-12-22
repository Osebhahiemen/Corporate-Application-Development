
import database.DatabaseFactory

import models.Clients
import models.Products
import models.Orders
import models.OrderItems
import models.Lab5Orders
import models.Lab5OrderItems

import operations.DslOperations
import operations.DaoOperations

import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager

import com.example.customers.infrastructure.OrderEventListener
import com.example.api.configureServer

import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    println("Starting database connection test...")

    val database = DatabaseFactory.database

    transaction(database) {
        exec("SELECT 1") {
            it.next()
            println("Database connection successful: ${it.getInt(1)}")
        }
    }
// }
//fun main() {
//
//    println("Starting Corporate Order Management System...")
//
//    // Connect to PostgreSQL
//    val database = DatabaseFactory.database
//
//    println("PostgreSQL connection established!")

    // Create tables using Exposed
    transaction(database) {
        SchemaUtils.create(
            Clients,
            Products,
            Orders,
            OrderItems,
            Lab5Orders,
            Lab5OrderItems
        )

        println("Database tables created successfully!")
    }

    // Existing DSL workflow
    //println("\nDSL API")
    //DslOperations.runCompleteOrderWorkflow()

    // Existing DAO workflow
    //println("\nDAO API")
    //DaoOperations.runCompleteDaoCrud()

    // Start event listener before accepting API requests
    OrderEventListener.start()

    println("Starting REST API on port 8080...")

    // Start Ktor server
    embeddedServer(
        Netty,
        port = 8080,
        host = "0.0.0.0"
    ) {
        configureServer()
    }.start(wait = true)
}
