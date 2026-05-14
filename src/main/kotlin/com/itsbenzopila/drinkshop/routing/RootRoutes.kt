package com.itsbenzopila.drinkshop.routing

import com.itsbenzopila.drinkshop.di.AppContainer
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.configureRouting(container: AppContainer) {
    routing {
        get("/") {
            call.respond(mapOf("service" to "drinkshop-backend", "status" to "ok"))
        }
        get("/health") {
            call.respond(HttpStatusCode.OK, mapOf("status" to "UP"))
        }

        route("/api/v1") {
            categoryRoutes(container)
            drinkRoutes(container)

            authenticate("firebase") {
                authRoutes(container)
                userRoutes(container)
                cartRoutes(container)
                orderRoutes(container)
            }
        }
    }
}
