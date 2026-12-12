package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.error.ConflictException
import com.kyovo.factory.pilot.domain.model.error.DomainException
import com.kyovo.factory.pilot.domain.model.error.InvalidValueException
import com.kyovo.factory.pilot.domain.model.error.NotFoundException
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.path
import io.ktor.server.response.respondText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ProblemDetails(val type: String, val title: String, val status: Int, val detail: String, val instance: String)

val problemJson: ContentType = ContentType("application", "problem+json")

fun Application.installProblemDetails() {
    install(StatusPages) {
        status(HttpStatusCode.NotFound) { call, status ->
            call.respondProblem(status, "The requested resource does not exist.")
        }
        exception<BadRequestException> { call, _ ->
            call.respondProblem(HttpStatusCode.BadRequest, "The request body is invalid.")
        }
        exception<DomainException> { call, cause ->
            call.respondProblem(httpStatusOf(cause), cause.message.orEmpty())
        }
        exception<Throwable> { call, _ ->
            call.respondProblem(HttpStatusCode.InternalServerError, "An unexpected error occurred.")
        }
    }
}

suspend fun ApplicationCall.respondProblem(status: HttpStatusCode, detail: String) {
    val problem = ProblemDetails("about:blank", status.description, status.value, detail, request.path())
    respondText(Json.encodeToString(ProblemDetails.serializer(), problem), problemJson, status)
}

private fun httpStatusOf(exception: DomainException): HttpStatusCode {
    return when (exception) {
        is InvalidValueException -> HttpStatusCode.BadRequest
        is NotFoundException -> HttpStatusCode.NotFound
        is ConflictException -> HttpStatusCode.Conflict
    }
}
