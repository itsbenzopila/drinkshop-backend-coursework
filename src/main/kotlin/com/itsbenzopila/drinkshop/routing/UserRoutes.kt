package com.itsbenzopila.drinkshop.routing

import com.itsbenzopila.drinkshop.di.AppContainer
import com.itsbenzopila.drinkshop.exception.DomainException
import com.itsbenzopila.drinkshop.presentation.dto.UpdateProfileRequest
import com.itsbenzopila.drinkshop.presentation.dto.toResponse
import com.itsbenzopila.drinkshop.security.FirebasePrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.route

fun Route.userRoutes(container: AppContainer) {
    route("/users") {
        get("/me") {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val user = container.getMeUseCase(principal.firebaseUid)
                ?: throw DomainException.NotFound("User. Call /auth/sync after sign-in.")
            call.respond(user.toResponse())
        }

        patch("/me") {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val user = container.getMeUseCase(principal.firebaseUid)
                ?: throw DomainException.NotFound("User")
            val body = call.receive<UpdateProfileRequest>()
            val updated = container.updateProfileUseCase(user.id, body.fullName, body.phone)
            call.respond(updated.toResponse())
        }
    }
}

internal suspend fun resolveUserId(
    container: AppContainer,
    principal: FirebasePrincipal,
): Long {
    val user = container.getMeUseCase(principal.firebaseUid)
        ?: throw DomainException.NotFound("User. Call /auth/sync after sign-in.")
    return user.id
}
