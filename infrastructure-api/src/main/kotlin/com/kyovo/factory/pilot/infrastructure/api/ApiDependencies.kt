package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.port.primary.CheckHealthUseCase
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import com.kyovo.factory.pilot.domain.port.primary.ListTasksUseCase

data class ApiDependencies(
    val checkHealth: CheckHealthUseCase,
    val createTask: CreateTaskUseCase,
    val listTasks: ListTasksUseCase,
    val completeTask: CompleteTaskUseCase,
)
