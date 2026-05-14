package com.itsbenzopila.drinkshop.services

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Бальная система покупателя «Магазин напитков».
 *
 * Формула:
 * - За каждые 100 ₽ суммы заказа (до списания баллов) начисляется 10 баллов.
 * - Списать можно не более 30 % суммы заказа.
 * - 1 балл = 1 ₽ при списании.
 */
class LoyaltyService(
    private val pointsPerHundredRubles: Int = 10,
    private val maxSpendShare: BigDecimal = BigDecimal("0.30"),
) {
    fun maxSpendablePoints(subtotal: BigDecimal): Int {
        return subtotal.multiply(maxSpendShare)
            .setScale(0, RoundingMode.DOWN)
            .toInt()
    }

    fun pointsEarnedFor(subtotal: BigDecimal): Int {
        val hundreds = subtotal.divide(BigDecimal(100), 0, RoundingMode.DOWN).toInt()
        return hundreds * pointsPerHundredRubles
    }
}
