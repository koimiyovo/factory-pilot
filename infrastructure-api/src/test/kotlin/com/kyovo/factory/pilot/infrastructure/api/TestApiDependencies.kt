package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.port.primary.CheckHealthUseCase
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.ListTasksUseCase
import java.util.UUID

fun apiDependenciesReporting(status: HealthStatus): ApiDependencies {
    val createdTasks = mutableListOf<Task>()
    return ApiDependencies(
        CheckHealthUseCase { status },
        createTaskWithRandomId(createdTasks),
        ListTasksUseCase { createdTasks.toList() },
    )
}

fun createTaskWithRandomId(createdTasks: MutableList<Task>): CreateTaskUseCase {
    return CreateTaskUseCase { command ->
        val task = Task(TaskId(UUID.randomUUID()), command.title, false)
        createdTasks.add(task)
        task
    }
}
