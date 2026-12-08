package com.example.restaurant.application

import com.example.restaurant.domain.MenuItem
import com.example.restaurant.domain.MenuItemRepository
import com.example.restaurant.domain.Restaurant
import com.example.restaurant.domain.RestaurantRepository
import com.example.restaurant.exception.BusinessException
import com.example.restaurant.exception.ErrorKind
import com.example.restaurant.security.AuthUser
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RestaurantApplicationService(
    private val restaurantRepository: RestaurantRepository,
    private val menuItemRepository: MenuItemRepository
) {

    @Transactional
    fun createRestaurant(name: String, managerId: String, caller: AuthUser): Restaurant {
        requireAdmin(caller)
        return restaurantRepository.save(Restaurant(name = name, managerId = managerId, open = false))
    }

    @Transactional(readOnly = true)
    fun listRestaurants(pageable: Pageable): Page<Restaurant> =
        restaurantRepository.findAll(pageable)

    @Transactional(readOnly = true)
    fun findRestaurant(restaurantId: Long): Restaurant =
        restaurantRepository.findById(restaurantId)
            .orElseThrow { notFound("Restaurant not found") }

    @Transactional
    fun open(restaurantId: Long, caller: AuthUser) {
        val restaurant = loadManaged(restaurantId, caller)
        restaurant.open()
        restaurantRepository.save(restaurant)
    }

    @Transactional
    fun close(restaurantId: Long, caller: AuthUser) {
        val restaurant = loadManaged(restaurantId, caller)
        restaurant.close()
        restaurantRepository.save(restaurant)
    }

    @Transactional
    fun addMenuItem(restaurantId: Long, name: String, price: Int, portionsLeft: Int, caller: AuthUser): MenuItem {
        val restaurant = loadManaged(restaurantId, caller)
        val menuItem = MenuItem(restaurantId = checkNotNull(restaurant.id), name = name, price = price, portionsLeft = portionsLeft)
        return try {
            menuItemRepository.save(menuItem)
        } catch (ex: DataIntegrityViolationException) {
            throw BusinessException(ErrorKind.CONFLICT, "Dish already on the menu", "A dish named '$name' already exists for this restaurant")
        }
    }

    @Transactional(readOnly = true)
    fun menu(restaurantId: Long, pageable: Pageable): Page<MenuItem> {
        findRestaurant(restaurantId)
        return menuItemRepository.findByRestaurantId(restaurantId, pageable)
    }

    @Transactional
    fun removeMenuItem(menuItemId: Long, caller: AuthUser) {
        val menuItem = menuItemRepository.findById(menuItemId).orElse(null) ?: return
        val restaurant = restaurantRepository.findById(menuItem.restaurantId)
            .orElseThrow { notFound("Restaurant not found") }
        requireManaged(restaurant, caller)
        menuItemRepository.delete(menuItem)
    }

    @Transactional
    fun restock(menuItemId: Long, amount: Int, caller: AuthUser): Int {
        val menuItem = menuItemRepository.findById(menuItemId).orElseThrow { notFound("Dish not found") }
        val restaurant = restaurantRepository.findById(menuItem.restaurantId)
            .orElseThrow { notFound("Restaurant not found") }
        requireManaged(restaurant, caller)
        menuItemRepository.addPortions(menuItemId, amount)
        return currentPortionsLeft(menuItemId)
    }

    @Transactional
    fun takePortion(menuItemId: Long, caller: AuthUser): Int {
        val menuItem = menuItemRepository.findById(menuItemId).orElseThrow { notFound("Dish not found") }
        val restaurant = restaurantRepository.findById(menuItem.restaurantId)
            .orElseThrow { notFound("Restaurant not found") }
        restaurant.requireOpen()

        val updatedRows = menuItemRepository.takePortion(menuItemId)
        if (updatedRows == 0) {
            throw BusinessException(ErrorKind.CONFLICT, "Sold out", "No portion left for this dish")
        }
        return currentPortionsLeft(menuItemId)
    }

    private fun currentPortionsLeft(menuItemId: Long): Int =
        menuItemRepository.findById(menuItemId).orElseThrow { notFound("Dish not found") }.portionsLeft

    private fun loadManaged(restaurantId: Long, caller: AuthUser): Restaurant {
        val restaurant = findRestaurant(restaurantId)
        requireManaged(restaurant, caller)
        return restaurant
    }

    private fun requireManaged(restaurant: Restaurant, caller: AuthUser) {
        if (!restaurant.isManagedBy(caller.subject, caller.isAdmin)) {
            throw BusinessException(ErrorKind.FORBIDDEN, "Forbidden", "You may not change this restaurant")
        }
    }

    private fun requireAdmin(caller: AuthUser) {
        if (!caller.isAdmin) {
            throw BusinessException(ErrorKind.FORBIDDEN, "Forbidden", "Only administrators may create a restaurant")
        }
    }

    private fun notFound(detail: String) = BusinessException(ErrorKind.NOT_FOUND, "Not found", detail)
}
