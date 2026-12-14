package com.kyovo.factory.pilot.infrastructure.persistence

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository

class InMemoryTaskRepository : TaskRepository {
    private val tasks = LinkedHashMap<TaskId, Task>()

    @Synchronized
    override fun save(task: Task) {
        tasks[task.id] = task
    }

    @Synchronized
    override fun findAll(): List<Task> {
        return tasks.values.toList()
    }

    @Synchronized
    override fun findById(id: TaskId): Task? {
        return tasks[id]
    }

    @Synchronized
    override fun delete(id: TaskId) {
        tasks.remove(id)
    }
}
