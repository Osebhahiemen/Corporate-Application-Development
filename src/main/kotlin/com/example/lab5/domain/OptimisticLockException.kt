package com.example.lab5.domain

class OptimisticLockException(
    message: String
) : RuntimeException(message)
