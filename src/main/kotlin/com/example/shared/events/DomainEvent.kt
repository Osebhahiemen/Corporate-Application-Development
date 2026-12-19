package com.example.shared.events

import java.time.Instant

interface DomainEvent {
    val occurredAt: Instant
}

