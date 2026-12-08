package com.example.restaurant.config

import com.example.restaurant.security.AuthInterceptor
import com.example.restaurant.security.TokenService
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig(private val tokenService: TokenService) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(AuthInterceptor(tokenService))
    }
}
