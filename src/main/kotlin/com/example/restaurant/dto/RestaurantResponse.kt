package com.example.restaurant.dto

import com.example.restaurant.domain.Restaurant

data class RestaurantResponse(
    val id: Long,
    val name: String,
    val managerId: String,
    val open: Boolean
)

fun Restaurant.toResponse(): RestaurantResponse =
    RestaurantResponse(
        id = checkNotNull(id),
        name = name,
        managerId = managerId,
        open = open
    )
