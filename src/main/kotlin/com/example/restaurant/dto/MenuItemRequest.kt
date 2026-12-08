package com.example.restaurant.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class MenuItemRequest(
    @field:NotBlank
    val name: String,
    @field:Min(1)
    val price: Int,
    @field:Min(0)
    val portionsLeft: Int
)
