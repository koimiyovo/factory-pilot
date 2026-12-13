package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskUseCase
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository

class UpdateTaskService(private val repository: TaskRepository) : UpdateTaskUseCase {
    override fun execute(command: UpdateTaskCommand): Task {
        val task = repository.findById(command.id) ?: throw TaskNotFoundException(command.id)
        val updatedTask = task.rewrite(command.title, command.description)
        repository.save(updatedTask)
        return updatedTask
    }
}
