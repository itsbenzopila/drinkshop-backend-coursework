package com.itsbenzopila.drinkshop.routing

import com.itsbenzopila.drinkshop.di.AppContainer
import com.itsbenzopila.drinkshop.exception.DomainException
import com.itsbenzopila.drinkshop.presentation.dto.toResponse
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route

fun Route.categoryRoutes(container: AppContainer) {
    route("/categories") {
        get {
            val categories = container.getCategoriesUseCase()
            call.respond(categories.map { it.toResponse() })
        }
    }
}

fun Route.drinkRoutes(container: AppContainer) {
    route("/drinks") {
        get {
            val categoryId = call.request.queryParameters["categoryId"]?.toLongOrNull()
            val drinks = container.getDrinksUseCase(categoryId)
            call.respond(drinks.map { it.toResponse() })
        }
        get("/{id}") {
            val id = call.parameters["id"]?.toLongOrNull()
                ?: throw DomainException.BadRequest("Invalid drink id")
            val drink = container.getDrinkByIdUseCase(id)
            call.respond(drink.toResponse())
        }
    }
}
