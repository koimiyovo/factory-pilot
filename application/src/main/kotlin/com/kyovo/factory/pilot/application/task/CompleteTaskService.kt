package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskUseCase
import com.kyovo.factory.pilot.domain.port.secondary.Clock
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository

class CompleteTaskService(private val repository: TaskRepository, private val clock: Clock) : CompleteTaskUseCase {
    override fun execute(command: CompleteTaskCommand): Task {
        val task = repository.findById(command.id) ?: throw TaskNotFoundException(command.id)
        val completedTask = task.complete(clock.now())
        repository.save(completedTask)
        return completedTask
    }
}
