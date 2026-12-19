
package com.example.customers.domain

interface CustomerRepository {

    fun register(customer: Customer): Customer

    fun findById(id: Int): Customer?

    fun findByEmail(email: String): Customer?
}
