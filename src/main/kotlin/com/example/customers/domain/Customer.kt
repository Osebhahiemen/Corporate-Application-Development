package com.example.customers.domain
import kotlinx.serialization.Serializable

@Serializable
data class Customer(
    val id: Int,
    val name: String,
    val email: String,
    val company: String
) {
    init {
        require(name.isNotBlank()) { "Name cannot be empty" }
        require(email.contains("@")) { "Invalid email" }
        require(company.isNotBlank()) { "Company cannot be empty" }
    }
}