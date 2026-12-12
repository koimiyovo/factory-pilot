package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.port.primary.ListTasksUseCase
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository

class ListTasksService(private val repository: TaskRepository) : ListTasksUseCase {
    override fun execute(): List<Task> {
        return repository.findAll()
    }
}
