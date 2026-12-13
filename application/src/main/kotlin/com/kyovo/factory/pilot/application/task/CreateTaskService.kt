package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskCommand
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskUseCase
import com.kyovo.factory.pilot.domain.port.secondary.TaskIdGenerator
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository

class CreateTaskService(private val repository: TaskRepository, private val idGenerator: TaskIdGenerator) : CreateTaskUseCase {
    override fun execute(command: CreateTaskCommand): Task {
        val task = Task(idGenerator.nextId(), command.title, command.description, false)
        repository.save(task)
        return task
    }
}
