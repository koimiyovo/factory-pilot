package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.port.primary.CheckHealthUseCase
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import java.util.UUID

fun apiDependenciesReporting(status: HealthStatus): ApiDependencies {
    return ApiDependencies(CheckHealthUseCase { status }, createTaskWithRandomId())
}

fun createTaskWithRandomId(): CreateTaskUseCase {
    return CreateTaskUseCase { command -> Task(TaskId(UUID.randomUUID()), command.title, false) }
}
