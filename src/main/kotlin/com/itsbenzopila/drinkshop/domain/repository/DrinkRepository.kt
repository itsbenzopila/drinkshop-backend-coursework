package com.itsbenzopila.drinkshop.domain.repository

import com.itsbenzopila.drinkshop.domain.model.Drink

interface DrinkRepository {
    suspend fun findAll(categoryId: Long? = null): List<Drink>
    suspend fun findById(id: Long): Drink?
}
