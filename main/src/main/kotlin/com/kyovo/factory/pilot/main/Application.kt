package com.kyovo.factory.pilot.main

import com.kyovo.factory.pilot.infrastructure.api.configureApi
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val port = System.getenv("PORT")?.toInt() ?: DEFAULT_PORT
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        configureApi(wiredDependencies())
    }.start(wait = true)
}

private const val DEFAULT_PORT = 8080
