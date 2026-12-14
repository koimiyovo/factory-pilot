package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.port.primary.DeleteTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.DeleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository

class DeleteTaskService(private val repository: TaskRepository) : DeleteTaskUseCase {
    override fun execute(command: DeleteTaskCommand) {
        repository.findById(command.id) ?: throw TaskNotFoundException(command.id)
        repository.delete(command.id)
    }
}
