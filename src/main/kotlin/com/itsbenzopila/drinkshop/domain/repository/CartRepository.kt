package com.itsbenzopila.drinkshop.domain.repository

import com.itsbenzopila.drinkshop.domain.model.Cart

interface CartRepository {
    suspend fun getCart(userId: Long): Cart
    suspend fun addOrIncrement(userId: Long, drinkId: Long, quantity: Int): Cart
    suspend fun updateQuantity(userId: Long, cartItemId: Long, quantity: Int): Cart
    suspend fun removeItem(userId: Long, cartItemId: Long): Cart
    suspend fun clear(userId: Long)
}
