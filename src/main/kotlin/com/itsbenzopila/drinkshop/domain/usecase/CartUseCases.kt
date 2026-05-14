package com.itsbenzopila.drinkshop.domain.usecase

import com.itsbenzopila.drinkshop.domain.model.Cart
import com.itsbenzopila.drinkshop.domain.repository.CartRepository
import com.itsbenzopila.drinkshop.domain.repository.DrinkRepository
import com.itsbenzopila.drinkshop.exception.DomainException

class GetCartUseCase(private val carts: CartRepository) {
    suspend operator fun invoke(userId: Long): Cart = carts.getCart(userId)
}

class AddToCartUseCase(
    private val carts: CartRepository,
    private val drinks: DrinkRepository,
) {
    suspend operator fun invoke(userId: Long, drinkId: Long, quantity: Int): Cart {
        require(quantity > 0) { "Quantity must be positive" }
        val drink = drinks.findById(drinkId) ?: throw DomainException.NotFound("Drink")
        if (!drink.inStock) throw DomainException.OutOfStock(drink.name)
        return carts.addOrIncrement(userId, drinkId, quantity)
    }
}

class UpdateCartItemUseCase(private val carts: CartRepository) {
    suspend operator fun invoke(userId: Long, cartItemId: Long, quantity: Int): Cart {
        if (quantity <= 0) return carts.removeItem(userId, cartItemId)
        return carts.updateQuantity(userId, cartItemId, quantity)
    }
}

class RemoveCartItemUseCase(private val carts: CartRepository) {
    suspend operator fun invoke(userId: Long, cartItemId: Long): Cart =
        carts.removeItem(userId, cartItemId)
}
