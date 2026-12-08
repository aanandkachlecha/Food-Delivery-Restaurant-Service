package com.example.restaurant.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(
    name = "menu_items",
    uniqueConstraints = [UniqueConstraint(name = "uk_menu_item_restaurant_name", columnNames = ["restaurant_id", "name"])]
)
class MenuItem(
    @Column(name = "restaurant_id", nullable = false)
    var restaurantId: Long,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var price: Int,

    @Column(name = "portions_left", nullable = false)
    var portionsLeft: Int
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
