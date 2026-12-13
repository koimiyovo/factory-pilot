package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskDescription
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.ListTasksUseCase
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.request.receive
import io.ktor.server.request.receiveText
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.util.UUID

fun Route.taskRoutes(createTask: CreateTaskUseCase, listTasks: ListTasksUseCase, completeTask: CompleteTaskUseCase) {
    post("/tasks") {
        val request = call.receiveCreateTaskRequest()
        val title = request.title
        if (title == null) {
            call.respondProblem(HttpStatusCode.BadRequest, "The title is required.")
            return@post
        }
        val task = createTask.execute(CreateTaskCommand(TaskTitle(title), request.description?.let { TaskDescription(it) }))
        call.response.header(HttpHeaders.Location, "${apiVersion(1)}/tasks/${task.id.value}")
        call.respond(HttpStatusCode.Created, task.toResponse())
    }
    get("/tasks") {
        call.respond(listTasks.execute().map { it.toResponse() })
    }
    patch("/tasks/{id}") {
        val id = taskIdOrNull(call.parameters["id"])
        if (id == null) {
            call.respondProblem(HttpStatusCode.NotFound, "The requested task does not exist.")
            return@patch
        }
        if (call.receive<CompleteTaskRequest>().completed != true) {
            call.respondProblem(HttpStatusCode.BadRequest, "Only completed=true is supported.")
            return@patch
        }
        call.respond(completeTask.execute(CompleteTaskCommand(id)).toResponse())
    }
}

private val lenientJson = Json { explicitNulls = false }

private suspend fun ApplicationCall.receiveCreateTaskRequest(): CreateTaskRequest {
    return try {
        lenientJson.decodeFromString<CreateTaskRequest>(receiveText())
    } catch (exception: SerializationException) {
        throw BadRequestException("The request body is invalid.", exception)
    }
}

private fun taskIdOrNull(text: String?): TaskId? {
    return runCatching { TaskId(UUID.fromString(text)) }.getOrNull()
}

private fun Task.toResponse(): TaskResponse {
    return TaskResponse(id.value.toString(), title.value, description?.value, completed)
}
