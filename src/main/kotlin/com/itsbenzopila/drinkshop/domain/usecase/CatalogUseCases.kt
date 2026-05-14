package com.itsbenzopila.drinkshop.domain.usecase

import com.itsbenzopila.drinkshop.domain.model.Category
import com.itsbenzopila.drinkshop.domain.model.Drink
import com.itsbenzopila.drinkshop.domain.repository.CategoryRepository
import com.itsbenzopila.drinkshop.domain.repository.DrinkRepository
import com.itsbenzopila.drinkshop.exception.DomainException

class GetCategoriesUseCase(private val categories: CategoryRepository) {
    suspend operator fun invoke(): List<Category> = categories.findAll()
}

class GetDrinksUseCase(private val drinks: DrinkRepository) {
    suspend operator fun invoke(categoryId: Long? = null): List<Drink> = drinks.findAll(categoryId)
}

class GetDrinkByIdUseCase(private val drinks: DrinkRepository) {
    suspend operator fun invoke(id: Long): Drink =
        drinks.findById(id) ?: throw DomainException.NotFound("Drink")
}
