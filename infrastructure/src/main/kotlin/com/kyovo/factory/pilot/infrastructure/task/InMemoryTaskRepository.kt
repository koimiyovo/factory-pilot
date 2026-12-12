package com.kyovo.factory.pilot.infrastructure.task

import com.kyovo.factory.pilot.application.port.TaskRepository
import com.kyovo.factory.pilot.domain.Task
import java.util.UUID

class InMemoryTaskRepository : TaskRepository {
    private val tasks = LinkedHashMap<UUID, Task>()

    @Synchronized
    override fun save(task: Task) {
        tasks[task.id] = task
    }

    @Synchronized
    override fun findAll(): List<Task> {
        return tasks.values.toList()
    }
}
