
package com.example.customers.application

import com.example.customers.domain.Customer
import com.example.customers.domain.CustomerRepository

class CustomerService(
    private val customerRepository: CustomerRepository
) {

    fun registerCustomer(customer: Customer): Customer {
        if (customerRepository.findByEmail(customer.email) != null) {
            throw IllegalArgumentException("Customer email already exists")
        }

        return customerRepository.register(customer)
    }

    fun findCustomer(id: Int): Customer? {
        return customerRepository.findById(id)
    }
}
