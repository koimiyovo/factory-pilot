package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskUseCase
import com.kyovo.factory.pilot.domain.port.secondary.Clock
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository

class UpdateTaskService(private val repository: TaskRepository, private val clock: Clock) : UpdateTaskUseCase {
    override fun execute(command: UpdateTaskCommand): Task {
        val task = repository.findById(command.id) ?: throw TaskNotFoundException(command.id)
        val updatedTask = task.update(command.title, command.description, clock.now())
        repository.save(updatedTask)
        return updatedTask
    }
}
