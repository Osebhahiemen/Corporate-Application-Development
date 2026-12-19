package com.example.orders.application

import com.example.orders.domain.Order
import com.example.orders.domain.OrderItem
import com.example.orders.domain.OrderRepository
import com.example.orders.domain.OrderStatus
import com.example.shared.events.EventBus
import com.example.shared.events.OrderPlaced
import kotlinx.coroutines.runBlocking

class OrderService(
    private val orderRepository: OrderRepository
) {


    fun placeOrder(
        customerId: Int,
        items: List<OrderItem>
    ): Order {

        require(items.isNotEmpty()) {
            "An order must contain at least one item"
        }

        val order = Order(
            id = 0,
            customerId = customerId,
            items = items,
            status = OrderStatus.PENDING
        )

        val savedOrder = orderRepository.save(order)

        runBlocking {
            EventBus.publish(
                OrderPlaced(
                    orderId = savedOrder.id,
                    customerId = savedOrder.customerId
                )
            )
        }

        return savedOrder
    }


    fun confirmOrder(orderId: Int): Order {
        val order = orderRepository.findById(orderId)
            ?: throw IllegalArgumentException("Order not found")

        val confirmedOrder = order.confirm()

        return orderRepository.save(confirmedOrder)
    }

    fun cancelOrder(orderId: Int): Order {
        val order = orderRepository.findById(orderId)
            ?: throw IllegalArgumentException("Order not found")

        val cancelledOrder = order.cancel()

        return orderRepository.save(cancelledOrder)
    }
}
