package com.itsbenzopila.drinkshop.security

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import io.ktor.http.HttpHeaders
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.log
import io.ktor.server.auth.AuthenticationConfig
import io.ktor.server.auth.AuthenticationContext
import io.ktor.server.auth.AuthenticationFailedCause
import io.ktor.server.auth.AuthenticationFunction
import io.ktor.server.auth.AuthenticationProvider
import io.ktor.server.auth.UnauthorizedResponse
import io.ktor.server.response.respond
import org.slf4j.LoggerFactory
import java.io.File
import java.io.FileInputStream

private val logger = LoggerFactory.getLogger("FirebaseAuth")

/**
 * Принципал, попадающий в `call.principal()` после успешной верификации Firebase ID-токена.
 */
data class FirebasePrincipal(
    val firebaseUid: String,
    val email: String?,
    val displayName: String?,
)

object FirebaseAdmin {
    @Volatile private var initialized = false

    fun init(projectId: String, credentialsPath: String) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val file = File(credentialsPath)
            require(file.exists()) {
                "Firebase service account file not found at: $credentialsPath"
            }
            val credentials = FileInputStream(file).use { stream ->
                GoogleCredentials.fromStream(stream)
            }
            val options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .setProjectId(projectId)
                .build()
            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options)
            }
            initialized = true
            logger.info("Firebase Admin SDK initialized for project '$projectId'")
        }
    }
}

class FirebaseAuthProvider internal constructor(
    config: Configuration,
) : AuthenticationProvider(config) {

    class Configuration internal constructor(name: String?) : Config(name) {
        var authFunction: AuthenticationFunction<String> = {
            throw NotImplementedError("Firebase authFunction not configured")
        }
        fun validate(block: suspend ApplicationCall.(String) -> Any?) {
            authFunction = block
        }
    }

    private val authFunction: AuthenticationFunction<String> = config.authFunction

    override suspend fun onAuthenticate(context: AuthenticationContext) {
        val call = context.call
        val authHeader = call.request.headers[HttpHeaders.Authorization]
        val token = authHeader?.removePrefix("Bearer ")?.trim().orEmpty()
        if (token.isBlank()) {
            context.challenge(KEY, AuthenticationFailedCause.NoCredentials) { challenge, c ->
                c.respond(UnauthorizedResponse())
                challenge.complete()
            }
            return
        }
        val principal = try {
            authFunction(call, token)
        } catch (e: FirebaseAuthException) {
            call.application.log.warn("Firebase token verification failed: ${e.message}")
            null
        } catch (e: IllegalArgumentException) {
            call.application.log.warn("Firebase token rejected: ${e.message}")
            null
        }
        if (principal == null) {
            context.challenge(KEY, AuthenticationFailedCause.InvalidCredentials) { challenge, c ->
                c.respond(UnauthorizedResponse())
                challenge.complete()
            }
        } else {
            context.principal(principal)
        }
    }

    companion object {
        private const val KEY = "FirebaseAuth"
    }
}

fun AuthenticationConfig.firebase(
    name: String? = "firebase",
    configure: FirebaseAuthProvider.Configuration.() -> Unit,
) {
    val provider = FirebaseAuthProvider(FirebaseAuthProvider.Configuration(name).apply(configure))
    register(provider)
}

suspend fun verifyFirebaseToken(token: String): FirebasePrincipal {
    val decoded = FirebaseAuth.getInstance().verifyIdToken(token)
    return FirebasePrincipal(
        firebaseUid = decoded.uid,
        email = decoded.email,
        displayName = decoded.name,
    )
}
