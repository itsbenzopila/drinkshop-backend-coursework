package com.itsbenzopila.drinkshop.data.database

import com.itsbenzopila.drinkshop.data.database.tables.CartItemTable
import com.itsbenzopila.drinkshop.data.database.tables.CategoryTable
import com.itsbenzopila.drinkshop.data.database.tables.DrinkTable
import com.itsbenzopila.drinkshop.data.database.tables.OrderItemTable
import com.itsbenzopila.drinkshop.data.database.tables.OrderTable
import com.itsbenzopila.drinkshop.data.database.tables.UserTable
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.config.ApplicationConfig
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {

    fun init(config: ApplicationConfig) {
        val dbConfig = config.config("database")
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = dbConfig.property("url").getString()
            driverClassName = dbConfig.property("driver").getString()
            username = dbConfig.property("user").getString()
            password = dbConfig.property("password").getString()
            maximumPoolSize = dbConfig.propertyOrNull("poolSize")?.getString()?.toInt() ?: 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        val dataSource = HikariDataSource(hikariConfig)
        Database.connect(dataSource)

        transaction {
            SchemaUtils.create(
                UserTable,
                CategoryTable,
                DrinkTable,
                CartItemTable,
                OrderTable,
                OrderItemTable,
            )
        }
    }

    suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}
