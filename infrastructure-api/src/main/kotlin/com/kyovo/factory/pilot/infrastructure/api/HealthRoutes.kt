package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.port.primary.CheckHealthUseCase
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

fun Route.healthRoutes(checkHealth: CheckHealthUseCase, path: String) {
    get(path) {
        val status = checkHealth.execute()
        call.respond(httpStatusOf(status), HealthResponse(status.name))
    }
}

private fun httpStatusOf(status: HealthStatus): HttpStatusCode {
    return when (status) {
        HealthStatus.UP -> HttpStatusCode.OK
        HealthStatus.DOWN -> HttpStatusCode.ServiceUnavailable
    }
}
