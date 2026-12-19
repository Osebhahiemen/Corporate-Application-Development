package com.example.api

import com.example.customers.application.CustomerService
import com.example.customers.domain.Customer
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class RegisterCustomerRequest(
    val name: String,
    val email: String,
    val company: String
)

fun Route.customerRoutes(
    customerService: CustomerService
) {
    route("/customers") {

        post {
            try {
                val request = call.receive<RegisterCustomerRequest>()

                val customer = customerService.registerCustomer(
                    Customer(
                        id = 0,
                        name = request.name,
                        email = request.email,
                        company = request.company
                    )
                )

                call.respond(HttpStatusCode.Created, customer)

            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to (e.message ?: "Invalid request"))
                )
            }
        }

        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(HttpStatusCode.BadRequest)
                return@get
            }

            val customer = customerService.findCustomer(id)

            if (customer == null) {
                call.respond(HttpStatusCode.NotFound)
            } else {
                call.respond(customer)
            }
        }
    }
}

