package com.kyovo.factory.pilot.app

import com.kyovo.factory.pilot.app.http.healthRoutes
import com.kyovo.factory.pilot.app.http.installProblemDetails
import com.kyovo.factory.pilot.app.http.taskRoutes
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing

fun Application.configure(dependencies: Dependencies) {
    install(ContentNegotiation) {
        json()
    }
    installProblemDetails()
    routing {
        healthRoutes(dependencies.checkHealth)
        taskRoutes(dependencies.createTask)
    }
}
