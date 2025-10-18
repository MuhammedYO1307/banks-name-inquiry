//package com.cuditest
//
//import com.cuditest.routes.bankRoutes
//import io.ktor.server.application.*
//import io.ktor.server.engine.*
//import io.ktor.server.netty.*
//import io.ktor.server.plugins.contentnegotiation.*
//import io.ktor.serialization.kotlinx.json.*
//import mu.KotlinLogging
//
//private val logger = KotlinLogging.logger {}
//
//fun main() {
//    logger.info { "🚀 Starting cuditest-banks-api..." }
//    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
//        module()
//    }.start(wait = true)
//}
//
//fun Application.module() {
//    install(ContentNegotiation) { json() }
//    bankRoutes()
//    logger.info { "Application module loaded successfully" }
//}
//
//

package com.cuditest

import com.cuditest.routes.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import mu.KotlinLogging

private val logger = KotlinLogging.logger {}

fun main(args: Array<String>): Unit = io.ktor.server.netty.EngineMain.main(args)

fun Application.module() {
    install(ContentNegotiation) { json() }
    bankRoutes()
}