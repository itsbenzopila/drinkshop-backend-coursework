package com.itsbenzopila.drinkshop

import com.itsbenzopila.drinkshop.data.database.DatabaseFactory
import com.itsbenzopila.drinkshop.data.database.seed.CatalogSeeder
import com.itsbenzopila.drinkshop.di.AppContainer
import com.itsbenzopila.drinkshop.plugins.configureHTTP
import com.itsbenzopila.drinkshop.plugins.configureSecurity
import com.itsbenzopila.drinkshop.plugins.configureSerialization
import com.itsbenzopila.drinkshop.plugins.configureStatusPages
import com.itsbenzopila.drinkshop.routing.configureRouting
import com.itsbenzopila.drinkshop.security.FirebaseAdmin
import io.ktor.server.application.Application
import io.ktor.server.netty.EngineMain
import kotlinx.coroutines.runBlocking

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    val firebaseConfig = environment.config.config("firebase")
    FirebaseAdmin.init(
        projectId = firebaseConfig.property("projectId").getString(),
        credentialsPath = firebaseConfig.property("credentialsPath").getString(),
    )

    DatabaseFactory.init(environment.config)
    runBlocking { CatalogSeeder.seedIfEmpty() }

    val container = AppContainer()

    configureSerialization()
    configureHTTP()
    configureStatusPages()
    configureSecurity()
    configureRouting(container)
}
