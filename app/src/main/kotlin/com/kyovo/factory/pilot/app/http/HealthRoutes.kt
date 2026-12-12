package com.kyovo.factory.pilot.app.http

import com.kyovo.factory.pilot.application.CheckHealth
import com.kyovo.factory.pilot.domain.HealthStatus
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

fun Route.healthRoutes(checkHealth: CheckHealth) {
    get("/health") {
        val status = checkHealth.execute()
        call.respond(httpStatusOf(status), HealthResponse(status.name))
    }
}

private fun httpStatusOf(status: HealthStatus): HttpStatusCode {
    return when (status)
    {
        HealthStatus.UP -> HttpStatusCode.OK
        HealthStatus.DOWN -> HttpStatusCode.ServiceUnavailable
    }
}
