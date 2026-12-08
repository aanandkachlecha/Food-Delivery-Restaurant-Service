package com.example.restaurant.dto

import com.example.restaurant.domain.MenuItem

data class MenuItemResponse(
    val id: Long,
    val restaurantId: Long,
    val name: String,
    val price: Int,
    val portionsLeft: Int
)

fun MenuItem.toResponse(): MenuItemResponse =
    MenuItemResponse(
        id = checkNotNull(id),
        restaurantId = restaurantId,
        name = name,
        price = price,
        portionsLeft = portionsLeft
    )
