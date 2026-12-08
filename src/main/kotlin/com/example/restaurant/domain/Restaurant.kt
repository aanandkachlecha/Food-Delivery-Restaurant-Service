package com.example.restaurant.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "restaurants")
class Restaurant(
    @Column(nullable = false)
    var name: String,

    @Column(name = "manager_id", nullable = false)
    var managerId: String,

    @Column(name = "is_open", nullable = false)
    var open: Boolean = false
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    fun isManagedBy(subject: String, admin: Boolean): Boolean =
        admin || managerId == subject

    fun open() {
        open = true
    }

    fun close() {
        open = false
    }

    fun requireOpen() {
        if (!open) {
            throw DomainRuleException("Restaurant closed", "The restaurant is closed")
        }
    }
}
