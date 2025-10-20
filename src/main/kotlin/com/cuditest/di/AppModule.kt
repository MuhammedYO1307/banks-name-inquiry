package com.cuditest.di

import com.cuditest.cache.LocalCache
import com.cuditest.cache.RedisCache
import com.cuditest.model.Bank
import com.cuditest.service.BankService
import com.cuditest.utils.HttpClientProvider
import io.ktor.client.*
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val appModule = module {
    single { HttpClientProvider() }
    single<HttpClient> { get<HttpClientProvider>().client }
    single<Json> { get<HttpClientProvider>().json }

    single {
        val redisUrl = getProperty<String>("ktor.redis.url")
        val redisTtl = getProperty<String>("ktor.redis.ttlSeconds").toLong()
        RedisCache(redisUrl, redisTtl)
    }

    single {
        val localTtl = getProperty<String>("ktor.cache.ttlMillis").toLong()
        LocalCache<List<Bank>>(localTtl)
    }

    single {
        BankService(
            baseUrl = getProperty("ktor.bankApi.url"),
            redisCache = get(),
            localCache = get(),
            client = get(),
            json = get(),
            maxRetries = getProperty<String>("ktor.bankApi.maxRetries").toInt()
        )
    }
}