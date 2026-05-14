package com.itsbenzopila.drinkshop.domain.usecase

import com.itsbenzopila.drinkshop.domain.model.Order
import com.itsbenzopila.drinkshop.domain.repository.CartRepository
import com.itsbenzopila.drinkshop.domain.repository.OrderRepository
import com.itsbenzopila.drinkshop.domain.repository.UserRepository
import com.itsbenzopila.drinkshop.exception.DomainException
import com.itsbenzopila.drinkshop.services.LoyaltyService
import java.math.BigDecimal

class PlaceOrderUseCase(
    private val carts: CartRepository,
    private val orders: OrderRepository,
    private val users: UserRepository,
    private val loyalty: LoyaltyService,
) {
    suspend operator fun invoke(userId: Long, pointsToSpend: Int): Order {
        require(pointsToSpend >= 0) { "Points to spend must be non-negative" }

        val cart = carts.getCart(userId)
        if (cart.items.isEmpty()) throw DomainException.CartEmpty()

        val subtotal = cart.subtotal
        val maxSpendable = loyalty.maxSpendablePoints(subtotal)
        if (pointsToSpend > maxSpendable) throw DomainException.TooManyPointsSpent(maxSpendable)

        val user = users.findById(userId) ?: throw DomainException.NotFound("User")
        if (user.bonusPoints < pointsToSpend) {
            throw DomainException.NotEnoughPoints(user.bonusPoints, pointsToSpend)
        }

        val totalPrice = subtotal.subtract(BigDecimal(pointsToSpend)).max(BigDecimal.ZERO)
        val pointsEarned = loyalty.pointsEarnedFor(subtotal)

        val order = orders.create(
            userId = userId,
            cart = cart,
            totalPrice = totalPrice,
            pointsEarned = pointsEarned,
            pointsSpent = pointsToSpend,
        )

        if (pointsToSpend > 0) users.spendBonusPoints(userId, pointsToSpend)
        if (pointsEarned > 0) users.addBonusPoints(userId, pointsEarned)

        carts.clear(userId)

        return order
    }
}

class GetOrdersUseCase(private val orders: OrderRepository) {
    suspend operator fun invoke(userId: Long): List<Order> = orders.findAllByUser(userId)
}

class GetOrderUseCase(private val orders: OrderRepository) {
    suspend operator fun invoke(userId: Long, orderId: Long): Order =
        orders.findByIdForUser(userId, orderId) ?: throw DomainException.NotFound("Order")
}
