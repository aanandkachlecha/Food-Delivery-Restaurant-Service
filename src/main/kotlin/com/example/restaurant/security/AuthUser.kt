package com.example.restaurant.security

data class AuthUser(
    val subject: String,
    val role: String
) {
    val isAdmin: Boolean get() = role == "ADMIN"
}
