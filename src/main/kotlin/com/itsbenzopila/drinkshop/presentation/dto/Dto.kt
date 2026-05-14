package com.itsbenzopila.drinkshop.presentation.dto

import com.itsbenzopila.drinkshop.domain.model.Cart
import com.itsbenzopila.drinkshop.domain.model.CartItemWithDrink
import com.itsbenzopila.drinkshop.domain.model.Category
import com.itsbenzopila.drinkshop.domain.model.Drink
import com.itsbenzopila.drinkshop.domain.model.Order
import com.itsbenzopila.drinkshop.domain.model.OrderItem
import com.itsbenzopila.drinkshop.domain.model.User
import kotlinx.serialization.Serializable

// ======== Auth & user ========

@Serializable
data class SyncRequest(
    val fullName: String? = null,
)

@Serializable
data class UserResponse(
    val id: Long,
    val firebaseUid: String,
    val email: String,
    val fullName: String?,
    val phone: String?,
    val bonusPoints: Int,
    val createdAt: String,
)

@Serializable
data class UpdateProfileRequest(
    val fullName: String? = null,
    val phone: String? = null,
)

fun User.toResponse() = UserResponse(
    id = id,
    firebaseUid = firebaseUid,
    email = email,
    fullName = fullName,
    phone = phone,
    bonusPoints = bonusPoints,
    createdAt = createdAt.toString(),
)

// ======== Catalog ========

@Serializable
data class CategoryResponse(
    val id: Long,
    val name: String,
    val iconUrl: String?,
)

@Serializable
data class DrinkResponse(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val description: String,
    val price: String,
    val imageUrl: String?,
    val volumeMl: Int,
    val inStock: Boolean,
)

fun Category.toResponse() = CategoryResponse(id = id, name = name, iconUrl = iconUrl)

fun Drink.toResponse() = DrinkResponse(
    id = id,
    categoryId = categoryId,
    name = name,
    description = description,
    price = price.toPlainString(),
    imageUrl = imageUrl,
    volumeMl = volumeMl,
    inStock = inStock,
)

// ======== Cart ========

@Serializable
data class AddToCartRequest(
    val drinkId: Long,
    val quantity: Int = 1,
)

@Serializable
data class UpdateCartItemRequest(
    val quantity: Int,
)

@Serializable
data class CartItemResponse(
    val id: Long,
    val drink: DrinkResponse,
    val quantity: Int,
    val lineTotal: String,
)

@Serializable
data class CartResponse(
    val items: List<CartItemResponse>,
    val subtotal: String,
)

fun CartItemWithDrink.toResponse() = CartItemResponse(
    id = id,
    drink = drink.toResponse(),
    quantity = quantity,
    lineTotal = lineTotal.toPlainString(),
)

fun Cart.toResponse() = CartResponse(
    items = items.map { it.toResponse() },
    subtotal = subtotal.toPlainString(),
)

// ======== Orders ========

@Serializable
data class PlaceOrderRequest(
    val pointsToSpend: Int = 0,
)

@Serializable
data class OrderItemResponse(
    val id: Long,
    val drinkId: Long,
    val drinkName: String,
    val quantity: Int,
    val priceAtPurchase: String,
)

@Serializable
data class OrderResponse(
    val id: Long,
    val totalPrice: String,
    val pointsEarned: Int,
    val pointsSpent: Int,
    val status: String,
    val createdAt: String,
    val items: List<OrderItemResponse>,
)

fun OrderItem.toResponse() = OrderItemResponse(
    id = id,
    drinkId = drinkId,
    drinkName = drinkName,
    quantity = quantity,
    priceAtPurchase = priceAtPurchase.toPlainString(),
)

fun Order.toResponse() = OrderResponse(
    id = id,
    totalPrice = totalPrice.toPlainString(),
    pointsEarned = pointsEarned,
    pointsSpent = pointsSpent,
    status = status.name,
    createdAt = createdAt.toString(),
    items = items.map { it.toResponse() },
)
