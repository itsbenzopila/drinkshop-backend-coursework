package com.itsbenzopila.drinkshop.exception

sealed class DomainException(message: String) : RuntimeException(message) {
    class NotFound(what: String) : DomainException("$what not found")
    class BadRequest(message: String) : DomainException(message)
    class Conflict(message: String) : DomainException(message)
    class OutOfStock(drinkName: String) : DomainException("Drink '$drinkName' is out of stock")
    class NotEnoughPoints(have: Int, need: Int) :
        DomainException("Not enough bonus points: have $have, need $need")
    class TooManyPointsSpent(maxAllowed: Int) :
        DomainException("Can spend at most $maxAllowed points on this order")
    class CartEmpty : DomainException("Cart is empty")
}
