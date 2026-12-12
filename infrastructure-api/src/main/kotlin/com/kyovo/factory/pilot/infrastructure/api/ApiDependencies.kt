package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.port.primary.CheckHealthUseCase
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase

data class ApiDependencies(val checkHealth: CheckHealthUseCase, val createTask: CreateTaskUseCase)
