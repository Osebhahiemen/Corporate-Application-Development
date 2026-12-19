package com.example.shared.events

import java.time.Instant

data class OrderPlaced(
    val orderId: Int,
    val customerId: Int,
    override val occurredAt: Instant = Instant.now()
) : DomainEvent

