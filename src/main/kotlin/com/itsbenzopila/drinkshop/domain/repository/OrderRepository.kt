package com.itsbenzopila.drinkshop.domain.repository

import com.itsbenzopila.drinkshop.domain.model.Cart
import com.itsbenzopila.drinkshop.domain.model.Order
import java.math.BigDecimal

interface OrderRepository {
    suspend fun create(
        userId: Long,
        cart: Cart,
        totalPrice: BigDecimal,
        pointsEarned: Int,
        pointsSpent: Int,
    ): Order

    suspend fun findAllByUser(userId: Long): List<Order>
    suspend fun findByIdForUser(userId: Long, orderId: Long): Order?
}
