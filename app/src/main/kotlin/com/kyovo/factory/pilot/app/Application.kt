package com.kyovo.factory.pilot.app

import com.kyovo.factory.pilot.application.CheckHealth
import com.kyovo.factory.pilot.application.CreateTask
import com.kyovo.factory.pilot.infrastructure.health.ProcessHealthProbe
import com.kyovo.factory.pilot.infrastructure.task.InMemoryTaskRepository
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val port = System.getenv("PORT")?.toInt() ?: DEFAULT_PORT
    val dependencies = Dependencies(CheckHealth(ProcessHealthProbe()), CreateTask(InMemoryTaskRepository()))
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        configure(dependencies)
    }.start(wait = true)
}

private const val DEFAULT_PORT = 8080
