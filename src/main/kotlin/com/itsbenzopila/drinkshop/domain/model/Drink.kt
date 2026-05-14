package com.itsbenzopila.drinkshop.domain.model

import java.math.BigDecimal

data class Drink(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val imageUrl: String?,
    val volumeMl: Int,
    val inStock: Boolean,
)
