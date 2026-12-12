package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.ListTasksUseCase
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post

fun Route.taskRoutes(createTask: CreateTaskUseCase, listTasks: ListTasksUseCase) {
    post("/tasks") {
        val title = call.receive<CreateTaskRequest>().title
        if (title == null) {
            call.respondProblem(HttpStatusCode.BadRequest, "The title is required.")
            return@post
        }
        val task = createTask.execute(CreateTaskCommand(TaskTitle(title)))
        call.response.header(HttpHeaders.Location, "${apiVersion(1)}/tasks/${task.id.value}")
        call.respond(HttpStatusCode.Created, task.toResponse())
    }
    get("/tasks") {
        call.respond(listTasks.execute().map { it.toResponse() })
    }
}

private fun Task.toResponse(): TaskResponse {
    return TaskResponse(id.value.toString(), title.value, completed)
}
