package com.itsbenzopila.drinkshop.routing

import com.itsbenzopila.drinkshop.di.AppContainer
import com.itsbenzopila.drinkshop.exception.DomainException
import com.itsbenzopila.drinkshop.presentation.dto.SyncRequest
import com.itsbenzopila.drinkshop.presentation.dto.toResponse
import com.itsbenzopila.drinkshop.security.FirebasePrincipal
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.principal
import io.ktor.server.request.receiveNullable
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(container: AppContainer) {
    route("/auth") {
        /**
         * Клиент после Firebase-логина дёргает этот эндпоинт с Bearer ID-token.
         * Бэк создаёт/находит пользователя в своей БД и возвращает профиль.
         */
        post("/sync") {
            val principal = call.principal<FirebasePrincipal>()
                ?: throw DomainException.BadRequest("Missing principal")
            val body = call.receiveNullable<SyncRequest>() ?: SyncRequest()
            val email = principal.email ?: throw DomainException.BadRequest("Email missing in Firebase token")
            val user = container.syncUserUseCase(
                firebaseUid = principal.firebaseUid,
                email = email,
                fullName = body.fullName ?: principal.displayName,
            )
            call.respond(HttpStatusCode.OK, user.toResponse())
        }
    }
}
