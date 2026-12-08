package com.example.restaurant

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class RestaurantApp

fun main(args: Array<String>) {
    runApplication<RestaurantApp>(*args)
}
