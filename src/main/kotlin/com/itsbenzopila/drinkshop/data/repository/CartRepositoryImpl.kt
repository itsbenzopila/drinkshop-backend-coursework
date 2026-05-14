package com.itsbenzopila.drinkshop.data.repository

import com.itsbenzopila.drinkshop.data.database.DatabaseFactory.dbQuery
import com.itsbenzopila.drinkshop.data.database.tables.CartItemTable
import com.itsbenzopila.drinkshop.data.database.tables.DrinkTable
import com.itsbenzopila.drinkshop.domain.model.Cart
import com.itsbenzopila.drinkshop.domain.model.CartItemWithDrink
import com.itsbenzopila.drinkshop.domain.model.Drink
import com.itsbenzopila.drinkshop.domain.repository.CartRepository
import com.itsbenzopila.drinkshop.exception.DomainException
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update

class CartRepositoryImpl : CartRepository {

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

    override suspend fun getCart(userId: Long): Cart = dbQuery {
        val rows = (CartItemTable innerJoin DrinkTable)
            .selectAll()
            .where { CartItemTable.userId eq userId }
            .orderBy(CartItemTable.id)
            .map { row ->
                CartItemWithDrink(
                    id = row[CartItemTable.id].value,
                    drink = row.toDrink(),
                    quantity = row[CartItemTable.quantity],
                )
            }
        Cart(rows)
    }

    override suspend fun addOrIncrement(userId: Long, drinkId: Long, quantity: Int): Cart {
        dbQuery {
            val existing = CartItemTable.selectAll()
                .where { (CartItemTable.userId eq userId) and (CartItemTable.drinkId eq drinkId) }
                .firstOrNull()
            if (existing == null) {
                CartItemTable.insert {
                    it[CartItemTable.userId] = userId
                    it[CartItemTable.drinkId] = drinkId
                    it[CartItemTable.quantity] = quantity
                }
            } else {
                val id = existing[CartItemTable.id].value
                val newQty = existing[CartItemTable.quantity] + quantity
                CartItemTable.update({ CartItemTable.id eq id }) {
                    it[CartItemTable.quantity] = newQty
                }
            }
        }
        return getCart(userId)
    }

    override suspend fun updateQuantity(userId: Long, cartItemId: Long, quantity: Int): Cart {
        require(quantity > 0) { "Quantity must be positive" }
        dbQuery {
            val updated = CartItemTable.update({
                (CartItemTable.id eq cartItemId) and (CartItemTable.userId eq userId)
            }) {
                it[CartItemTable.quantity] = quantity
            }
            if (updated == 0) throw DomainException.NotFound("Cart item")
        }
        return getCart(userId)
    }

    override suspend fun removeItem(userId: Long, cartItemId: Long): Cart {
        dbQuery {
            CartItemTable.deleteWhere {
                (CartItemTable.id eq cartItemId) and (CartItemTable.userId eq userId)
            }
        }
        return getCart(userId)
    }

    override suspend fun clear(userId: Long) {
        dbQuery {
            CartItemTable.deleteWhere { CartItemTable.userId eq userId }
        }
    }
}
