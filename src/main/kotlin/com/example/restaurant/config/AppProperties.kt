package com.example.restaurant.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app")
data class AppProperties(
    val instanceId: String = "unknown",
    val token: Token = Token()
) {
    data class Token(
        val secret: String = "dev-secret-change-me",
        val ttlSeconds: Long = 3600
    )
}
