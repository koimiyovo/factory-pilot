package com.kyovo.factory.pilot.domain.port.secondary

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId

interface TaskRepository {
    fun save(task: Task)

    fun findAll(): List<Task>

    fun findById(id: TaskId): Task?

    fun delete(id: TaskId)
}
