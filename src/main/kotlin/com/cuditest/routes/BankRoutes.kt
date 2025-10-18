package com.cuditest.routes

import com.cuditest.cache.LocalCache
import com.cuditest.cache.RedisCache
import com.cuditest.model.Bank
import com.cuditest.service.BankService
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

fun Application.bankRoutes() {
    val config = environment.config
    val redisUrl = config.property("ktor.redis.url").getString()
    val redisTtl = config.property("ktor.redis.ttlSeconds").getString().toLong()
    val localTtl = config.property("ktor.cache.ttlMillis").getString().toLong()
    val apiUrl = config.property("ktor.bankApi.url").getString()
    val maxRetries = config.property("ktor.bankApi.maxRetries").getString().toInt()

    val redisCache = RedisCache(redisUrl, redisTtl)
    val localCache = LocalCache<List<Bank>>(localTtl)
    val bankService = BankService(apiUrl, redisCache, localCache, maxRetries)

    routing {
        get("/banks") {
            val refresh = call.request.queryParameters["refresh"]?.toBoolean() ?: false
            val banks = bankService.getBanks(forceRefresh = refresh)
            logger.info { "📦 /banks returned ${banks.size} records (refresh=$refresh)" }
            call.respond(banks)
        }
    }
}
