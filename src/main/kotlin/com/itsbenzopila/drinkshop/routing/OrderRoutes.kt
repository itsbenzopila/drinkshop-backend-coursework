package com.itsbenzopila.drinkshop.routing

import com.itsbenzopila.drinkshop.di.AppContainer
import com.itsbenzopila.drinkshop.exception.DomainException
import com.itsbenzopila.drinkshop.presentation.dto.PlaceOrderRequest
import com.itsbenzopila.drinkshop.presentation.dto.toResponse
import com.itsbenzopila.drinkshop.security.FirebasePrincipal
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.principal
import io.ktor.server.request.receiveNullable
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.orderRoutes(container: AppContainer) {
    route("/orders") {
        get {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val userId = resolveUserId(container, principal)
            val orders = container.getOrdersUseCase(userId)
            call.respond(orders.map { it.toResponse() })
        }
        get("/{id}") {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val userId = resolveUserId(container, principal)
            val orderId = call.parameters["id"]?.toLongOrNull()
                ?: throw DomainException.BadRequest("Invalid order id")
            val order = container.getOrderUseCase(userId, orderId)
            call.respond(order.toResponse())
        }
        post {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val userId = resolveUserId(container, principal)
            val body = call.receiveNullable<PlaceOrderRequest>() ?: PlaceOrderRequest()
            val order = container.placeOrderUseCase(userId, body.pointsToSpend)
            call.respond(HttpStatusCode.Created, order.toResponse())
        }
    }
}
