package com.kyovo.factory.pilot.application.port

import com.kyovo.factory.pilot.domain.Task

interface TaskRepository {
    fun save(task: Task)

    fun findAll(): List<Task>
}
