package com.kyovo.factory.pilot.main

import com.kyovo.factory.pilot.application.health.CheckHealthService
import com.kyovo.factory.pilot.application.task.CompleteTaskService
import com.kyovo.factory.pilot.application.task.CreateTaskService
import com.kyovo.factory.pilot.application.task.DeleteTaskService
import com.kyovo.factory.pilot.application.task.ListTasksService
import com.kyovo.factory.pilot.application.task.UpdateTaskService
import com.kyovo.factory.pilot.infrastructure.api.ApiDependencies
import com.kyovo.factory.pilot.infrastructure.persistence.InMemoryTaskRepository
import com.kyovo.factory.pilot.infrastructure.system.ProcessHealthProbe
import com.kyovo.factory.pilot.infrastructure.system.RandomTaskIdGenerator
import com.kyovo.factory.pilot.infrastructure.system.SystemClock

fun wiredDependencies(): ApiDependencies {
    val healthProbe = ProcessHealthProbe()
    val taskRepository = InMemoryTaskRepository()
    val taskIdGenerator = RandomTaskIdGenerator()
    val clock = SystemClock()
    return ApiDependencies(
        CheckHealthService(healthProbe),
        CreateTaskService(taskRepository, taskIdGenerator, clock),
        ListTasksService(taskRepository),
        CompleteTaskService(taskRepository, clock),
        UpdateTaskService(taskRepository, clock),
        DeleteTaskService(taskRepository),
    )
}
