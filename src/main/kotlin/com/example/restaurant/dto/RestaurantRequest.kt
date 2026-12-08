package com.example.restaurant.dto

import jakarta.validation.constraints.NotBlank

data class RestaurantRequest(
    @field:NotBlank
    val name: String,
    @field:NotBlank
    val managerId: String
)
