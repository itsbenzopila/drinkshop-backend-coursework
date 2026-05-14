package com.itsbenzopila.drinkshop.plugins

import com.itsbenzopila.drinkshop.exception.DomainException
import com.itsbenzopila.drinkshop.presentation.dto.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<DomainException.NotFound> { call, cause ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse("not_found", cause.message ?: "Not found"))
        }
        exception<DomainException.BadRequest> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("bad_request", cause.message ?: "Bad request"))
        }
        exception<DomainException.Conflict> { call, cause ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse("conflict", cause.message ?: "Conflict"))
        }
        exception<DomainException.OutOfStock> { call, cause ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse("out_of_stock", cause.message ?: "Out of stock"))
        }
        exception<DomainException.NotEnoughPoints> { call, cause ->
            call.respond(HttpStatusCode.UnprocessableEntity, ErrorResponse("not_enough_points", cause.message ?: "Not enough points"))
        }
        exception<DomainException.TooManyPointsSpent> { call, cause ->
            call.respond(HttpStatusCode.UnprocessableEntity, ErrorResponse("too_many_points", cause.message ?: "Too many points spent"))
        }
        exception<DomainException.CartEmpty> { call, _ ->
            call.respond(HttpStatusCode.UnprocessableEntity, ErrorResponse("cart_empty", "Cart is empty"))
        }
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("bad_request", cause.message ?: "Bad request"))
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled exception", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("internal_error", "Internal server error"))
        }
    }
}
