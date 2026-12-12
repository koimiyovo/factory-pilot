package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.task.Task

fun interface CreateTaskUseCase {
    fun execute(command: CreateTaskCommand): Task
}
