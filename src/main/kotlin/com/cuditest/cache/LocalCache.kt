package com.cuditest.cache

import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

class LocalCache<T>(private val ttlMillis: Long) {
    private var value: T? = null
    private var timestamp: Long = 0

    fun get(): T? {
        val expired = System.currentTimeMillis() - timestamp > ttlMillis
        if (expired) {
            logger.info { "Local cache expired — clearing data" }
            value = null
        }
        return value
    }

    fun put(newValue: T) {
        value = newValue
        timestamp = System.currentTimeMillis()
        logger.info { "Local cache updated at ${timestamp}" }
    }
}
