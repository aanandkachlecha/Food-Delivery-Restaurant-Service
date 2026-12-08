package com.example.restaurant.dto

import jakarta.validation.constraints.Min

data class RestockRequest(
    @field:Min(1)
    val amount: Int
)
