package com.cuditest.routes

import com.cuditest.service.BankService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import mu.KotlinLogging
import org.koin.ktor.ext.inject

private val logger = KotlinLogging.logger {}

fun Application.bankRoutes() {
    val bankService by inject<BankService>()

    routing {
        get("/banks") {
            try {
                val refresh = call.request.queryParameters["refresh"]?.toBoolean() ?: false
                val banks = bankService.getBanks(forceRefresh = refresh)
                logger.info { "/banks returned ${banks.size} records (refresh=$refresh)" }
                call.respond(HttpStatusCode.OK, banks)
            } catch (e: Exception) {
                logger.error(e) { "Error fetching banks: ${e.message}" }
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to fetch banks", "message" to "Internal Server Error occurred")
                )
            }
        }
    }
}
