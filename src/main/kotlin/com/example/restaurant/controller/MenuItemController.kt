package com.example.restaurant.controller

import com.example.restaurant.application.RestaurantApplicationService
import com.example.restaurant.dto.PortionResponse
import com.example.restaurant.dto.RestockRequest
import com.example.restaurant.exception.BusinessException
import com.example.restaurant.exception.ErrorKind
import com.example.restaurant.security.AUTH_USER_ATTRIBUTE
import com.example.restaurant.security.AuthUser
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/menu-items")
class MenuItemController(
    private val restaurantApplicationService: RestaurantApplicationService
) {

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun remove(
        @PathVariable id: Long,
        @RequestAttribute(name = AUTH_USER_ATTRIBUTE, required = false) authUser: AuthUser?
    ) {
        restaurantApplicationService.removeMenuItem(id, requireAuth(authUser))
    }

    @PostMapping("/{id}/restock")
    fun restock(
        @PathVariable id: Long,
        @Valid @RequestBody request: RestockRequest,
        @RequestAttribute(name = AUTH_USER_ATTRIBUTE, required = false) authUser: AuthUser?
    ): PortionResponse =
        PortionResponse(restaurantApplicationService.restock(id, request.amount, requireAuth(authUser)))

    @PostMapping("/{id}/portions")
    fun takePortion(
        @PathVariable id: Long,
        @RequestAttribute(name = AUTH_USER_ATTRIBUTE, required = false) authUser: AuthUser?
    ): PortionResponse =
        PortionResponse(restaurantApplicationService.takePortion(id, requireAuth(authUser)))

    private fun requireAuth(authUser: AuthUser?): AuthUser =
        authUser ?: throw BusinessException(ErrorKind.UNAUTHORIZED, "Unauthorized", "A valid token is required")
}
