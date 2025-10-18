package com.cuditest.service

import com.cuditest.cache.LocalCache
import com.cuditest.cache.RedisCache
import com.cuditest.model.Bank
import com.cuditest.utils.HttpClientProvider
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

@Serializable
private data class PaystackWrapper<T>(val status: Boolean, val data: T)

class BankService(
    private val baseUrl: String,
    private val redisCache: RedisCache,
    private val localCache: LocalCache<List<Bank>>,
    private val maxRetries: Int
) {
    private val client = HttpClientProvider.client
    private val json = HttpClientProvider.json
    private val cacheKey = "banks_list"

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
                if (response.status == HttpStatusCode.OK) {
                    val body = response.bodyAsText()
                    val wrapper = json.decodeFromString<PaystackWrapper<List<Bank>>>(body)
                    val banks = wrapper.data.map { it.copy(iconUrl = generateBankIcon(it.slug)) }

                    val jsonString = json.encodeToString(banks)
                    redisCache.set(cacheKey, jsonString)
                    localCache.put(banks)
                    logger.info { "Fetched banks successfully from API" }

                    return banks
                } else {
                    logger.warn { "Bad status ${response.status} when fetching banks" }
                }
            } catch (e: Exception) {
                logger.warn { "Attempt ${attempt + 1} failed: ${e.message}" }
                delay(1000L * (attempt + 1))
            }
        }

        logger.error { "All retries failed — returning stale cache if available" }
        return localCache.get() ?: emptyList()
    }

    private fun generateBankIcon(slug: String?): String =
        // mock cdn
        "https://cdn.cuditest.com/icons/${slug ?: "default"}.png"
}
