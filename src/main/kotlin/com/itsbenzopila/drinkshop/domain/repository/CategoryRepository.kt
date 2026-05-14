package com.itsbenzopila.drinkshop.domain.repository

import com.itsbenzopila.drinkshop.domain.model.Category

interface CategoryRepository {
    suspend fun findAll(): List<Category>
}
