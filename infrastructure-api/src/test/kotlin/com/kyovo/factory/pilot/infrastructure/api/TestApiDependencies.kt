package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.model.task.Timestamp
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.DeleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskUseCase
import java.time.Instant
import java.util.*

fun apiDependenciesReporting(status: HealthStatus): ApiDependencies {
    return apiDependenciesReportingAt(status) { Instant.now() }
}

fun apiDependenciesReportingAt(status: HealthStatus, now: () -> Instant): ApiDependencies {
    val createdTasks = mutableListOf<Task>()
    return ApiDependencies(
        { status },
        createTaskWithRandomId(createdTasks, now),
        { createdTasks.toList() },
        completeTaskIn(createdTasks, now),
        updateTaskIn(createdTasks, now),
        deleteTaskIn(createdTasks),
    )
}

fun createTaskWithRandomId(createdTasks: MutableList<Task>, now: () -> Instant): CreateTaskUseCase {
    return CreateTaskUseCase { command ->
        val createdAt = Timestamp(now())
        val task = Task(TaskId(UUID.randomUUID()), command.title, command.description, createdAt, createdAt, null)
        createdTasks.add(task)
        task
    }
}

fun completeTaskIn(createdTasks: MutableList<Task>, now: () -> Instant): CompleteTaskUseCase {
    return CompleteTaskUseCase { command ->
        val index = createdTasks.indexOfFirst { it.id == command.id }
        if (index < 0) {
            throw TaskNotFoundException(command.id)
        }
        val completedTask = createdTasks[index].complete(Timestamp(now()))
        createdTasks[index] = completedTask
        completedTask
    }
}

fun updateTaskIn(createdTasks: MutableList<Task>, now: () -> Instant): UpdateTaskUseCase {
    return UpdateTaskUseCase { command ->
        val index = createdTasks.indexOfFirst { it.id == command.id }
        if (index < 0) {
            throw TaskNotFoundException(command.id)
        }
        val updatedTask = createdTasks[index].update(command.title, command.description, Timestamp(now()))
        createdTasks[index] = updatedTask
        updatedTask
    }
}

fun deleteTaskIn(createdTasks: MutableList<Task>): DeleteTaskUseCase {
    return DeleteTaskUseCase { command ->
        if (!createdTasks.removeIf { it.id == command.id }) {
            throw TaskNotFoundException(command.id)
        }
    }
}
