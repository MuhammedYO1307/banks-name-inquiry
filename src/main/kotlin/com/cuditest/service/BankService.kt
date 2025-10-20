package com.cuditest.service

import com.cuditest.cache.LocalCache
import com.cuditest.cache.RedisCache
import com.cuditest.model.Bank
import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

@Serializable
private data class PaystackWrapper<T>(val status: Boolean, val data: T)

class BankService(
    private val baseUrl: String,
    private val redisCache: RedisCache,
    private val localCache: LocalCache<List<Bank>>,
    private val client: HttpClient,
    private val json: Json,
    private val maxRetries: Int
) {
    private val cacheKey = "banks_list"

    private val retryStatuses = setOf(
        HttpStatusCode.BadGateway,
        HttpStatusCode.ServiceUnavailable,
        HttpStatusCode.GatewayTimeout
    )

    suspend fun getBanks(forceRefresh: Boolean = false): List<Bank> {
        localCache.get()?.takeUnless { forceRefresh }?.let {
            logger.info { "Using LOCAL cache (fresh)" }
            return it
        }

        redisCache.get(cacheKey)?.takeUnless { forceRefresh }?.let { jsonString ->
            logger.info { "Using REDIS cache" }
            val banks = json.decodeFromString<List<Bank>>(jsonString)
            localCache.put(banks)
            return banks
        }

        logger.info { "Fetching banks from external API..." }
        repeat(maxRetries) { attempt ->
            try {
                val response: HttpResponse = client.get(baseUrl)

                when {
                    response.status == HttpStatusCode.OK -> {
                        return try {
                            val body = response.bodyAsText()
                            val wrapper = json.decodeFromString<PaystackWrapper<List<Bank>>>(body)
                            val banks = wrapper.data.map { it.copy(iconUrl = generateBankIcon(it.slug)) }

                            val jsonString = json.encodeToString(banks)
                            redisCache.set(cacheKey, jsonString)
                            localCache.put(banks)
                            logger.info { "Fetched banks successfully from API" }

                            banks
                        } catch (e: Exception) {
                            logger.error { "Error parsing response: ${e.message}" }
                            localCache.get() ?: emptyList()
                        }
                    }

                    response.status in retryStatuses -> {
                        logger.warn { "Attempt ${attempt + 1}/$maxRetries failed with status ${response.status}" }
                        if (attempt < maxRetries - 1) {
                            delay(1000L * (attempt + 1))
                        }
                    }

                    else -> {
                        logger.error { "Client error occurred: ${response.status}" }
                        return localCache.get() ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                logger.warn { "Attempt ${attempt + 1}/$maxRetries failed with exception: ${e.message}" }
                if (attempt < maxRetries - 1) {
                    delay(1000L * (attempt + 1))
                }
            }
        }

        logger.error { "All $maxRetries retries exhausted — returning stale cache if available" }
        return localCache.get() ?: emptyList()
    }

    private fun generateBankIcon(slug: String?): String =
        "https://cdn.cuditest.com/icons/${slug ?: "default"}.png"
}
