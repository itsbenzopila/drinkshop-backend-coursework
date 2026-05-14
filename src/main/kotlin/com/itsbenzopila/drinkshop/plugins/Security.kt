package com.itsbenzopila.drinkshop.plugins

import com.itsbenzopila.drinkshop.security.firebase
import com.itsbenzopila.drinkshop.security.verifyFirebaseToken
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication

fun Application.configureSecurity() {
    install(Authentication) {
        firebase("firebase") {
            validate { token -> verifyFirebaseToken(token) }
        }
    }
}
