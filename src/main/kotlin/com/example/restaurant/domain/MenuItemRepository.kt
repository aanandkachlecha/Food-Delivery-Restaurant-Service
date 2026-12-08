package com.example.restaurant.domain

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Transactional

interface MenuItemRepository : JpaRepository<MenuItem, Long> {

    fun findByRestaurantId(restaurantId: Long, pageable: Pageable): Page<MenuItem>

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("update MenuItem m set m.portionsLeft = m.portionsLeft - 1 where m.id = :id and m.portionsLeft > 0")
    fun takePortion(@Param("id") id: Long): Int

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("update MenuItem m set m.portionsLeft = m.portionsLeft + :amount where m.id = :id")
    fun addPortions(@Param("id") id: Long, @Param("amount") amount: Int): Int
}
