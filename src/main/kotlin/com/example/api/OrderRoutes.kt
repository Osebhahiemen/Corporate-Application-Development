
package com.example.api

import com.example.orders.application.OrderService
import com.example.orders.domain.OrderItem
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class OrderItemRequest(
    val productId: Int,
    val quantity: Int,
    val unitPrice: String
)

@Serializable
data class PlaceOrderRequest(
    val customerId: Int,
    val items: List<OrderItemRequest>
)

@Serializable
data class OrderResponse(
    val id: Int,
    val customerId: Int,
    val status: String,
    val totalAmount: String
)

fun Route.orderRoutes(orderService: OrderService) {

    route("/orders") {

        post {
            try {
                val request = call.receive<PlaceOrderRequest>()

                val order = orderService.placeOrder(
                    customerId = request.customerId,
                    items = request.items.map {
                        OrderItem(
                            productId = it.productId,
                            quantity = it.quantity,
                            unitPrice = BigDecimal(it.unitPrice)
                        )
                    }
                )

                call.respond(
                    HttpStatusCode.Created,
                    OrderResponse(
                        id = order.id,
                        customerId = order.customerId,
                        status = order.status.name,
                        totalAmount = order.totalAmount().toPlainString()
                    )
                )

            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to (e.message ?: "Invalid order"))
                )
            }
        }

        post("/{id}/confirm") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }

            try {
                val order = orderService.confirmOrder(id)

                call.respond(
                    OrderResponse(
                        order.id,
                        order.customerId,
                        order.status.name,
                        order.totalAmount().toPlainString()
                    )
                )
            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to (e.message ?: "Unable to confirm order"))
                )
            }
        }

        post("/{id}/cancel") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }

            try {
                val order = orderService.cancelOrder(id)

                call.respond(
                    OrderResponse(
                        order.id,
                        order.customerId,
                        order.status.name,
                        order.totalAmount().toPlainString()
                    )
                )
            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to (e.message ?: "Unable to cancel order"))
                )
            }
        }
    }
}
