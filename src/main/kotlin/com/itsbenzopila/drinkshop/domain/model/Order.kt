package com.itsbenzopila.drinkshop.domain.model

import java.math.BigDecimal
import java.time.Instant

enum class OrderStatus { CREATED, PAID, DELIVERED, CANCELLED }

data class OrderItem(
    val id: Long,
    val orderId: Long,
    val drinkId: Long,
    val drinkName: String,
    val quantity: Int,
    val priceAtPurchase: BigDecimal,
)

data class Order(
    val id: Long,
    val userId: Long,
    val totalPrice: BigDecimal,
    val pointsEarned: Int,
    val pointsSpent: Int,
    val status: OrderStatus,
    val createdAt: Instant,
    val items: List<OrderItem>,
)
