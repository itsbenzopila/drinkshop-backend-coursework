package com.itsbenzopila.drinkshop.data.repository

import com.itsbenzopila.drinkshop.data.database.DatabaseFactory.dbQuery
import com.itsbenzopila.drinkshop.data.database.tables.OrderItemTable
import com.itsbenzopila.drinkshop.data.database.tables.OrderTable
import com.itsbenzopila.drinkshop.domain.model.Cart
import com.itsbenzopila.drinkshop.domain.model.Order
import com.itsbenzopila.drinkshop.domain.model.OrderItem
import com.itsbenzopila.drinkshop.domain.model.OrderStatus
import com.itsbenzopila.drinkshop.domain.repository.OrderRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import java.math.BigDecimal

class OrderRepositoryImpl : OrderRepository {

    private fun ResultRow.toOrderItem(): OrderItem = OrderItem(
        id = this[OrderItemTable.id].value,
        orderId = this[OrderItemTable.orderId].value,
        drinkId = this[OrderItemTable.drinkId].value,
        drinkName = this[OrderItemTable.drinkName],
        quantity = this[OrderItemTable.quantity],
        priceAtPurchase = this[OrderItemTable.priceAtPurchase],
    )

    private fun ResultRow.toOrder(items: List<OrderItem>): Order = Order(
        id = this[OrderTable.id].value,
        userId = this[OrderTable.userId].value,
        totalPrice = this[OrderTable.totalPrice],
        pointsEarned = this[OrderTable.pointsEarned],
        pointsSpent = this[OrderTable.pointsSpent],
        status = runCatching { OrderStatus.valueOf(this[OrderTable.status]) }
            .getOrDefault(OrderStatus.CREATED),
        createdAt = this[OrderTable.createdAt],
        items = items,
    )

    override suspend fun create(
        userId: Long,
        cart: Cart,
        totalPrice: BigDecimal,
        pointsEarned: Int,
        pointsSpent: Int,
    ): Order = dbQuery {
        val orderId = OrderTable.insertAndGetId {
            it[OrderTable.userId] = userId
            it[OrderTable.totalPrice] = totalPrice
            it[OrderTable.pointsEarned] = pointsEarned
            it[OrderTable.pointsSpent] = pointsSpent
            it[OrderTable.status] = OrderStatus.CREATED.name
        }.value

        cart.items.forEach { item ->
            OrderItemTable.insert {
                it[OrderItemTable.orderId] = orderId
                it[OrderItemTable.drinkId] = item.drink.id
                it[OrderItemTable.drinkName] = item.drink.name
                it[OrderItemTable.quantity] = item.quantity
                it[OrderItemTable.priceAtPurchase] = item.drink.price
            }
        }

        val items = OrderItemTable.selectAll()
            .where { OrderItemTable.orderId eq orderId }
            .map { it.toOrderItem() }
        OrderTable.selectAll().where { OrderTable.id eq orderId }.first().toOrder(items)
    }

    override suspend fun findAllByUser(userId: Long): List<Order> = dbQuery {
        val orderRows = OrderTable.selectAll()
            .where { OrderTable.userId eq userId }
            .orderBy(OrderTable.id to SortOrder.DESC)
            .toList()

        val ids = orderRows.map { it[OrderTable.id].value }
        val itemsByOrder = if (ids.isEmpty()) {
            emptyMap()
        } else {
            OrderItemTable.selectAll()
                .where { OrderItemTable.orderId inList ids }
                .map { it.toOrderItem() }
                .groupBy { it.orderId }
        }

        orderRows.map { row -> row.toOrder(itemsByOrder[row[OrderTable.id].value].orEmpty()) }
    }

    override suspend fun findByIdForUser(userId: Long, orderId: Long): Order? = dbQuery {
        val row = OrderTable.selectAll()
            .where { (OrderTable.id eq orderId) and (OrderTable.userId eq userId) }
            .firstOrNull() ?: return@dbQuery null
        val items = OrderItemTable.selectAll()
            .where { OrderItemTable.orderId eq orderId }
            .map { it.toOrderItem() }
        row.toOrder(items)
    }
}
