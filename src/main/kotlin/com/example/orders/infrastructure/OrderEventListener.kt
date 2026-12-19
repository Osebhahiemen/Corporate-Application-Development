
package com.example.customers.infrastructure

import com.example.shared.events.EventBus
import com.example.shared.events.OrderPlaced
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object OrderEventListener {

    private val scope = CoroutineScope(Dispatchers.IO)

    fun start() {
        scope.launch {
            EventBus.events.collect { event ->

                if (event is OrderPlaced) {
                    println(
                        "CUSTOMERS MODULE: Received OrderPlaced event. " +
                                "Order ID: ${event.orderId}, " +
                                "Customer ID: ${event.customerId}"
                    )
                }
            }
        }
    }
}
