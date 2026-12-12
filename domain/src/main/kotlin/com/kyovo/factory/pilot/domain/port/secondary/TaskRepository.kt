package com.kyovo.factory.pilot.domain.port.secondary

import com.kyovo.factory.pilot.domain.model.task.Task

interface TaskRepository {
    fun save(task: Task)

    fun findAll(): List<Task>
}
