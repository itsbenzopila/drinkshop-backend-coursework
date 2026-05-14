package com.itsbenzopila.drinkshop.routing

import com.itsbenzopila.drinkshop.di.AppContainer
import com.itsbenzopila.drinkshop.exception.DomainException
import com.itsbenzopila.drinkshop.presentation.dto.AddToCartRequest
import com.itsbenzopila.drinkshop.presentation.dto.UpdateCartItemRequest
import com.itsbenzopila.drinkshop.presentation.dto.toResponse
import com.itsbenzopila.drinkshop.security.FirebasePrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.cartRoutes(container: AppContainer) {
    route("/cart") {
        get {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val userId = resolveUserId(container, principal)
            call.respond(container.getCartUseCase(userId).toResponse())
        }
        post("/items") {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val userId = resolveUserId(container, principal)
            val body = call.receive<AddToCartRequest>()
            val cart = container.addToCartUseCase(userId, body.drinkId, body.quantity)
            call.respond(cart.toResponse())
        }
        patch("/items/{id}") {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val userId = resolveUserId(container, principal)
            val itemId = call.parameters["id"]?.toLongOrNull()
                ?: throw DomainException.BadRequest("Invalid item id")
            val body = call.receive<UpdateCartItemRequest>()
            val cart = container.updateCartItemUseCase(userId, itemId, body.quantity)
            call.respond(cart.toResponse())
        }
        delete("/items/{id}") {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val userId = resolveUserId(container, principal)
            val itemId = call.parameters["id"]?.toLongOrNull()
                ?: throw DomainException.BadRequest("Invalid item id")
            val cart = container.removeCartItemUseCase(userId, itemId)
            call.respond(cart.toResponse())
        }
    }
}
