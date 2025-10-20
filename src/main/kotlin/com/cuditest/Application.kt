package com.cuditest

import com.cuditest.di.appModule
import com.cuditest.routes.bankRoutes
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Dependency Injection Config
    val cfg = environment.config
    install(Koin) {
        slf4jLogger()
        properties(
            mapOf(
                "ktor.bankApi.url" to (cfg.propertyOrNull("ktor.bankApi.url")?.getString() ?: ""),
                "ktor.bankApi.maxRetries" to (cfg.propertyOrNull("ktor.bankApi.maxRetries")?.getString() ?: "3"),
                "ktor.redis.url" to (cfg.propertyOrNull("ktor.redis.url")?.getString() ?: "redis://localhost:6379"),
                "ktor.redis.ttlSeconds" to (cfg.propertyOrNull("ktor.redis.ttlSeconds")?.getString() ?: "3600"),
                "ktor.cache.ttlMillis" to (cfg.propertyOrNull("ktor.cache.ttlMillis")?.getString() ?: "60000")
            )
        )
        modules(appModule)
    }

    // Serialization config
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    // Routes
    bankRoutes()
}