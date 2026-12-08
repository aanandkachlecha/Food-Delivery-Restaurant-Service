package com.example.restaurant.controller

import com.example.restaurant.application.RestaurantApplicationService
import com.example.restaurant.dto.MenuItemRequest
import com.example.restaurant.dto.MenuItemResponse
import com.example.restaurant.dto.PageResponse
import com.example.restaurant.dto.RestaurantRequest
import com.example.restaurant.dto.RestaurantResponse
import com.example.restaurant.dto.toPageResponse
import com.example.restaurant.dto.toResponse
import com.example.restaurant.exception.BusinessException
import com.example.restaurant.exception.ErrorKind
import com.example.restaurant.security.AUTH_USER_ATTRIBUTE
import com.example.restaurant.security.AuthUser
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/restaurants")
class RestaurantController(
    private val restaurantApplicationService: RestaurantApplicationService
) {

    @PostMapping
    fun create(
        @Valid @RequestBody request: RestaurantRequest,
        @RequestAttribute(name = AUTH_USER_ATTRIBUTE, required = false) authUser: AuthUser?
    ): ResponseEntity<RestaurantResponse> {
        val restaurant = restaurantApplicationService.createRestaurant(request.name, request.managerId, requireAuth(authUser))
        return ResponseEntity.created(URI.create("/restaurants/${restaurant.id}")).body(restaurant.toResponse())
    }

    @GetMapping
    fun list(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PageResponse<RestaurantResponse> =
        restaurantApplicationService.listRestaurants(PageRequest.of(page, size)).toPageResponse { it.toResponse() }

    @GetMapping("/{id}")
    fun findOne(@PathVariable id: Long): RestaurantResponse =
        restaurantApplicationService.findRestaurant(id).toResponse()

    @PostMapping("/{id}/open")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun open(
        @PathVariable id: Long,
        @RequestAttribute(name = AUTH_USER_ATTRIBUTE, required = false) authUser: AuthUser?
    ) {
        restaurantApplicationService.open(id, requireAuth(authUser))
    }

    @PostMapping("/{id}/close")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun close(
        @PathVariable id: Long,
        @RequestAttribute(name = AUTH_USER_ATTRIBUTE, required = false) authUser: AuthUser?
    ) {
        restaurantApplicationService.close(id, requireAuth(authUser))
    }

    @PostMapping("/{id}/menu-items")
    fun addMenuItem(
        @PathVariable id: Long,
        @Valid @RequestBody request: MenuItemRequest,
        @RequestAttribute(name = AUTH_USER_ATTRIBUTE, required = false) authUser: AuthUser?
    ): ResponseEntity<MenuItemResponse> {
        val menuItem = restaurantApplicationService.addMenuItem(
            id, request.name, request.price, request.portionsLeft, requireAuth(authUser)
        )
        return ResponseEntity.created(URI.create("/menu-items/${menuItem.id}")).body(menuItem.toResponse())
    }

    @GetMapping("/{id}/menu")
    fun menu(
        @PathVariable id: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PageResponse<MenuItemResponse> =
        restaurantApplicationService.menu(id, PageRequest.of(page, size)).toPageResponse { it.toResponse() }

    private fun requireAuth(authUser: AuthUser?): AuthUser =
        authUser ?: throw BusinessException(ErrorKind.UNAUTHORIZED, "Unauthorized", "A valid token is required")
}
