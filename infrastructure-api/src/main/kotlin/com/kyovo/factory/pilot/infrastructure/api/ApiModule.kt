package com.kyovo.factory.pilot.infrastructure.api

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json

fun Application.configureApi(dependencies: ApiDependencies) {
    install(ContentNegotiation) {
        json(Json { explicitNulls = false })
    }
    installProblemDetails()
    routing {
        healthRoutes(dependencies.checkHealth, "/health")
        apiRoutes(dependencies)
    }
}
