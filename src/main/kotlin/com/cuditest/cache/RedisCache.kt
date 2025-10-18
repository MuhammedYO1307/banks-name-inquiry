package com.cuditest.cache

import io.lettuce.core.RedisClient
import io.lettuce.core.api.sync.RedisCommands
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

class RedisCache(url: String, private val ttlSeconds: Long) {
    private val client = RedisClient.create(url)
    private val connection = client.connect()
    private val commands: RedisCommands<String, String> = connection.sync()

    fun get(key: String): String? {
        val result = commands.get(key)
        logger.info { "Redis ${if (result != null) "HIT" else "MISS"} for key '$key'" }
        return result
    }

    fun set(key: String, value: String) {
        commands.setex(key, ttlSeconds, value)
        logger.info { "Redis cache SET key '$key' (TTL=$ttlSeconds seconds)" }
    }

    fun close() {
        connection.close()
        client.shutdown()
    }
}
