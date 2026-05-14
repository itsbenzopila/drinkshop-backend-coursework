package com.itsbenzopila.drinkshop.data.repository

import com.itsbenzopila.drinkshop.data.database.DatabaseFactory.dbQuery
import com.itsbenzopila.drinkshop.data.database.tables.DrinkTable
import com.itsbenzopila.drinkshop.domain.model.Drink
import com.itsbenzopila.drinkshop.domain.repository.DrinkRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.selectAll

class DrinkRepositoryImpl : DrinkRepository {

    private fun ResultRow.toDrink(): Drink = Drink(
        id = this[DrinkTable.id].value,
        categoryId = this[DrinkTable.categoryId].value,
        name = this[DrinkTable.name],
        description = this[DrinkTable.description],
        price = this[DrinkTable.price],
        imageUrl = this[DrinkTable.imageUrl],
        volumeMl = this[DrinkTable.volumeMl],
        inStock = this[DrinkTable.inStock],
    )

    override suspend fun findAll(categoryId: Long?): List<Drink> = dbQuery {
        val query = if (categoryId != null) {
            DrinkTable.selectAll().where { DrinkTable.categoryId eq categoryId }
        } else {
            DrinkTable.selectAll()
        }
        query.orderBy(DrinkTable.id).map { it.toDrink() }
    }

    override suspend fun findById(id: Long): Drink? = dbQuery {
        DrinkTable.selectAll().where { DrinkTable.id eq id }.firstOrNull()?.toDrink()
    }
}
