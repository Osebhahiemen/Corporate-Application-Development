
package com.example.api

import com.example.orders.application.OrderService
import com.example.orders.infrastructure.ExposedOrderRepository
import com.example.customers.application.CustomerService
import com.example.customers.infrastructure.ExposedCustomerRepository
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.routing.*

fun Application.configureServer() {

    install(ContentNegotiation) {
        json()
    }

    val customerRepository = ExposedCustomerRepository()
    val customerService = CustomerService(customerRepository)

    val orderRepository = ExposedOrderRepository()
    val orderService = OrderService(orderRepository)

    routing {
        customerRoutes(customerService)
        orderRoutes(orderService)
    }
}
