package com.kyovo.factory.pilot.app.http

import com.kyovo.factory.pilot.application.CreateTask
import com.kyovo.factory.pilot.application.CreateTaskResult
import com.kyovo.factory.pilot.domain.Task
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.taskRoutes(createTask: CreateTask) {
    route("/api/v1/tasks") {
        post {
            val request = call.receive<CreateTaskRequest>()
            val title = request.title
            if (title == null) {
                call.respondProblem(HttpStatusCode.BadRequest, "The title is required.")
                return@post
            }
            when (val result = createTask.execute(title)) {
                is CreateTaskResult.Created -> {
                    call.response.header(HttpHeaders.Location, "/api/v1/tasks/${result.task.id}")
                    call.respond(HttpStatusCode.Created, result.task.toResponse())
                }

                CreateTaskResult.BlankTitle ->
                    call.respondProblem(HttpStatusCode.BadRequest, "The title must not be blank.")

                CreateTaskResult.TitleTooLong ->
                    call.respondProblem(HttpStatusCode.BadRequest, "The title must not exceed 200 characters.")
            }
        }
    }
}

private fun Task.toResponse(): TaskResponse {
    return TaskResponse(id.toString(), title.value, completed)
}
