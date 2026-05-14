package com.itsbenzopila.drinkshop.data.repository

import com.itsbenzopila.drinkshop.data.database.DatabaseFactory.dbQuery
import com.itsbenzopila.drinkshop.data.database.tables.CategoryTable
import com.itsbenzopila.drinkshop.domain.model.Category
import com.itsbenzopila.drinkshop.domain.repository.CategoryRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.selectAll

class CategoryRepositoryImpl : CategoryRepository {

    private fun ResultRow.toCategory(): Category = Category(
        id = this[CategoryTable.id].value,
        name = this[CategoryTable.name],
        iconUrl = this[CategoryTable.iconUrl],
    )

    override suspend fun findAll(): List<Category> = dbQuery {
        CategoryTable.selectAll().orderBy(CategoryTable.id).map { it.toCategory() }
    }
}
