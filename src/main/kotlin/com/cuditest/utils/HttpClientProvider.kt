package com.cuditest.utils

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json
import io.ktor.serialization.kotlinx.json.*

object HttpClientProvider {
    val json = Json { ignoreUnknownKeys = true }
    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(HttpClientProvider.json)
        }
    }
}
