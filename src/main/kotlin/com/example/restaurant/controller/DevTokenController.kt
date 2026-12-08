package com.example.restaurant.controller

import com.example.restaurant.security.TokenService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

data class DevTokenRequest(
    @field:NotBlank
    val subject: String,
    @field:Pattern(regexp = "ADMIN|MANAGER|CUSTOMER")
    val role: String
)

data class DevTokenResponse(val token: String)

@RestController
class DevTokenController(private val tokenService: TokenService) {

    @PostMapping("/dev/tokens")
    fun issueToken(@Valid @RequestBody request: DevTokenRequest): DevTokenResponse =
        DevTokenResponse(tokenService.issue(request.subject, request.role))
}
