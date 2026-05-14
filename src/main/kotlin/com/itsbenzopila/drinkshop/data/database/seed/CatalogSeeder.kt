package com.itsbenzopila.drinkshop.data.database.seed

import com.itsbenzopila.drinkshop.data.database.DatabaseFactory.dbQuery
import com.itsbenzopila.drinkshop.data.database.tables.CategoryTable
import com.itsbenzopila.drinkshop.data.database.tables.DrinkTable
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import java.math.BigDecimal

object CatalogSeeder {

    suspend fun seedIfEmpty() = dbQuery {
        if (CategoryTable.selectAll().count() > 0L) return@dbQuery

        val coffeeId = CategoryTable.insertAndGetId {
            it[name] = "Кофе"
            it[iconUrl] = "https://uxwing.com/wp-content/themes/uxwing/download/food-and-drinks/coffee-icon.png"
        }.value
        val teaId = CategoryTable.insertAndGetId {
            it[name] = "Чай"
            it[iconUrl] = "https://uxwing.com/wp-content/themes/uxwing/download/household-and-furniture/teapot-icon.png"
        }.value
        val sodaId = CategoryTable.insertAndGetId {
            it[name] = "Газировка"
            it[iconUrl] = "https://uxwing.com/wp-content/themes/uxwing/download/food-and-drinks/soda-glass-bottle-icon.png"
        }.value
        val freshId = CategoryTable.insertAndGetId {
            it[name] = "Свежевыжатые соки"
            it[iconUrl] = "https://uxwing.com/wp-content/themes/uxwing/download/food-and-drinks/juice-icon.png"
        }.value

        data class Seed(
            val categoryId: Long,
            val name: String,
            val description: String,
            val price: String,
            val volumeMl: Int,
            val imageUrl: String,
        )

        val seeds = listOf(
            Seed(coffeeId, "Эспрессо", "Классический крепкий эспрессо.", "180.00", 30,
                "https://west4.coffee/uploads/blog/article/104/c291_2020-11-20_11-25-45.jpg"),
            Seed(coffeeId, "Капучино", "Эспрессо с молочной пеной.", "250.00", 250,
                "https://plus.unsplash.com/premium_photo-1673545518947-ddf3240090b1?q=80&w=687&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D"),
            Seed(coffeeId, "Латте", "Мягкий вкус с большим количеством молока.", "280.00", 350,
                "https://www.nestleprofessional.ru/sites/default/files/styles/450px_width/public/2025-04/LATTE%20MACCHIATO_1.jpg"),
            Seed(coffeeId, "Раф", "Сливочный кофе с ванилью.", "320.00", 300,
                "https://static-sl.insales.ru/files/1/2883/17050435/original/raf-kofe.jpg"),
            Seed(teaId, "Зелёный чай", "Сенча, средний лист.", "150.00", 400,
                "https://icdn.lenta.ru/images/2024/11/07/17/20241107175234981/detail_c4a2c9f8bc43f8a8792d9fe966832364.jpg"),
            Seed(teaId, "Чёрный чай", "Цейлонский, насыщенный.", "150.00", 400,
                "https://e2.edimdoma.ru/data/ingredients/0000/1200/1200-ed4_wide.jpg"),
            Seed(teaId, "Облепиховый чай", "С имбирём и мёдом.", "260.00", 400,
                "https://www.rusteaco.ru/upload/medialibrary/586/5868886c6881b2c1cea07b0bf494a493.png"),
            Seed(sodaId, "Кола", "Классическая, охлаждённая.", "180.00", 330,
                "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=600"),
            Seed(sodaId, "Добрый-Лимон", "Лимон-лайм.", "180.00", 330,
                "https://park-food.ru/wa-data/public/shop/products/97/01/197/images/340/340.970.png"),
            Seed(freshId, "Апельсиновый фреш", "200 мл апельсинов, никакого сахара.", "320.00", 250,
                "https://images.unsplash.com/photo-1613478223719-2ab802602423?w=600"),
            Seed(freshId, "Яблочный фреш", "Сладкий и слегка кислый.", "290.00", 250,
                "https://planetsushi.ru/wa-data/public/shop/products/05/09/30905/images/10119482/10119482.900x616.jpg"),
            Seed(freshId, "Морковный фреш", "С имбирём по желанию.", "270.00", 250,
                "https://plus.unsplash.com/premium_photo-1726842349081-86a2b7c28bee?w=600&auto=format&fit=crop&q=60&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8NXx8Y2Fycm90JTIwanVpY2V8ZW58MHx8MHx8fDA%3D"),
        )

        seeds.forEach { s ->
            DrinkTable.insertAndGetId {
                it[categoryId] = org.jetbrains.exposed.dao.id.EntityID(s.categoryId, CategoryTable)
                it[name] = s.name
                it[description] = s.description
                it[price] = BigDecimal(s.price)
                it[volumeMl] = s.volumeMl
                it[imageUrl] = s.imageUrl
                it[inStock] = true
            }
        }
    }
}
