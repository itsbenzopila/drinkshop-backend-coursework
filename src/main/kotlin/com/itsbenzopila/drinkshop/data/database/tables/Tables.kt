package com.itsbenzopila.drinkshop.data.database.tables

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object UserTable : LongIdTable("users") {
    val firebaseUid = varchar("firebase_uid", 128).uniqueIndex()
    val email = varchar("email", 320)
    val fullName = varchar("full_name", 256).nullable()
    val phone = varchar("phone", 32).nullable()
    val bonusPoints = integer("bonus_points").default(0)
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }
}

object CategoryTable : LongIdTable("categories") {
    val name = varchar("name", 128)
    val iconUrl = varchar("icon_url", 1024).nullable()
}

object DrinkTable : LongIdTable("drinks") {
    val categoryId = reference("category_id", CategoryTable)
    val name = varchar("name", 256)
    val description = text("description").default("")
    val price = decimal("price", 10, 2)
    val imageUrl = varchar("image_url", 1024).nullable()
    val volumeMl = integer("volume_ml").default(0)
    val inStock = bool("in_stock").default(true)
}

object CartItemTable : LongIdTable("cart_items") {
    val userId = reference("user_id", UserTable)
    val drinkId = reference("drink_id", DrinkTable)
    val quantity = integer("quantity")

    init {
        uniqueIndex("cart_items_user_drink_idx", userId, drinkId)
    }
}

object OrderTable : LongIdTable("orders") {
    val userId = reference("user_id", UserTable)
    val totalPrice = decimal("total_price", 10, 2)
    val pointsEarned = integer("points_earned").default(0)
    val pointsSpent = integer("points_spent").default(0)
    val status = varchar("status", 32).default("Создан")
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }
}

object OrderItemTable : LongIdTable("order_items") {
    val orderId = reference("order_id", OrderTable)
    val drinkId = reference("drink_id", DrinkTable)
    val drinkName = varchar("drink_name", 256)
    val quantity = integer("quantity")
    val priceAtPurchase = decimal("price_at_purchase", 10, 2)
}
