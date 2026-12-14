package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskDescription
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.DeleteTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.DeleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.ListTasksUseCase
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskUseCase
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import java.util.UUID

fun Route.taskRoutes(
    createTask: CreateTaskUseCase,
    listTasks: ListTasksUseCase,
    completeTask: CompleteTaskUseCase,
    updateTask: UpdateTaskUseCase,
    deleteTask: DeleteTaskUseCase,
) {
    createTaskRoute(createTask)
    listTasksRoute(listTasks)
    updateTaskRoute(updateTask)
    completeTaskRoute(completeTask)
    deleteTaskRoute(deleteTask)
}

private fun Route.createTaskRoute(createTask: CreateTaskUseCase) {
    post("/tasks") {
        val request = call.receive<CreateTaskRequest>()
        val title = request.title
        if (title == null) {
            call.respondProblem(HttpStatusCode.BadRequest, "The title is required.")
            return@post
        }
        val task = createTask.execute(CreateTaskCommand(TaskTitle(title), request.description?.let { TaskDescription(it) }))
        call.response.header(HttpHeaders.Location, "${apiVersion(1)}/tasks/${task.id.value}")
        call.respond(HttpStatusCode.Created, task.toResponse())
    }
}

private fun Route.listTasksRoute(listTasks: ListTasksUseCase) {
    get("/tasks") {
        call.respond(listTasks.execute().map { it.toResponse() })
    }
}

private fun Route.updateTaskRoute(updateTask: UpdateTaskUseCase) {
    put("/tasks/{id}") {
        val id = taskIdOrNull(call.parameters["id"])
        if (id == null) {
            call.respondProblem(HttpStatusCode.NotFound, "The requested task does not exist.")
            return@put
        }
        val request = call.receive<UpdateTaskRequest>()
        val title = request.title
        if (title == null) {
            call.respondProblem(HttpStatusCode.BadRequest, "The title is required.")
            return@put
        }
        val command = UpdateTaskCommand(id, TaskTitle(title), request.description?.let { TaskDescription(it) })
        call.respond(updateTask.execute(command).toResponse())
    }
}

private fun Route.completeTaskRoute(completeTask: CompleteTaskUseCase) {
    put("/tasks/{id}/completion") {
        val id = taskIdOrNull(call.parameters["id"])
        if (id == null) {
            call.respondProblem(HttpStatusCode.NotFound, "The requested task does not exist.")
            return@put
        }
        call.respond(completeTask.execute(CompleteTaskCommand(id)).toResponse())
    }
}

private fun Route.deleteTaskRoute(deleteTask: DeleteTaskUseCase) {
    delete("/tasks/{id}") {
        val id = taskIdOrNull(call.parameters["id"])
        if (id == null) {
            call.respondProblem(HttpStatusCode.NotFound, "The requested task does not exist.")
            return@delete
        }
        deleteTask.execute(DeleteTaskCommand(id))
        call.respond(HttpStatusCode.NoContent)
    }
}

private fun taskIdOrNull(text: String?): TaskId? {
    return runCatching { TaskId(UUID.fromString(text)) }.getOrNull()
}

private fun Task.toResponse(): TaskResponse {
    return TaskResponse(
        id.value.toString(),
        title.value,
        description?.value,
        createdAt.value.toString(),
        updatedAt.value.toString(),
        CompletionTimeResponse(completedAt?.value?.toString()),
    )
}
