package com.example.restaurant.config

import jakarta.servlet.Filter
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component

// Stamps responses with the answering instance id so statelessness is observable across instances.
@Component
class InstanceFilter(private val appProperties: AppProperties) : Filter {

    override fun doFilter(request: ServletRequest, response: ServletResponse, chain: FilterChain) {
        (response as? HttpServletResponse)?.setHeader("X-Instance-Id", appProperties.instanceId)
        chain.doFilter(request, response)
    }
}
