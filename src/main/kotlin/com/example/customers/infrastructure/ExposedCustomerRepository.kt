
package com.example.customers.infrastructure

import com.example.customers.domain.Customer
import com.example.customers.domain.CustomerRepository
import database.DatabaseFactory
import org.jetbrains.exposed.v1.jdbc.Database
import models.Clients
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class ExposedCustomerRepository(
    private val database: Database = DatabaseFactory.database
) : CustomerRepository {

    override fun register(customer: Customer): Customer =
        transaction(database) {
            val inserted = Clients.insert {
                it[name] = customer.name
                it[email] = customer.email
                it[company] = customer.company
            }

            customer.copy(id = inserted[Clients.id].value)
        }

    override fun findById(id: Int): Customer? =
        transaction(database) {
            Clients.selectAll()
                .where { Clients.id eq id }
                .singleOrNull()
                ?.let {
                    Customer(
                        id = it[Clients.id].value,
                        name = it[Clients.name],
                        email = it[Clients.email],
                        company = it[Clients.company]
                    )
                }
        }

    override fun findByEmail(email: String): Customer? =
        transaction(database) {
            Clients.selectAll()
                .where { Clients.email eq email }
                .singleOrNull()
                ?.let {
                    Customer(
                        id = it[Clients.id].value,
                        name = it[Clients.name],
                        email = it[Clients.email],
                        company = it[Clients.company]
                    )
                }
        }
}
