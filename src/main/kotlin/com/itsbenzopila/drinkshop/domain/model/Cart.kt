package com.itsbenzopila.drinkshop.domain.model

import java.math.BigDecimal

data class CartItem(
    val id: Long,
    val userId: Long,
    val drinkId: Long,
    val quantity: Int,
)

data class CartItemWithDrink(
    val id: Long,
    val drink: Drink,
    val quantity: Int,
) {
    val lineTotal: BigDecimal get() = drink.price.multiply(BigDecimal(quantity))
}

data class Cart(
    val items: List<CartItemWithDrink>,
) {
    val subtotal: BigDecimal
        get() = items.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.lineTotal) }
}
