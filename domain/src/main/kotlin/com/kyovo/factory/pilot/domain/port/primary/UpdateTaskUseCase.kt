package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.task.Task

fun interface UpdateTaskUseCase {
    fun execute(command: UpdateTaskCommand): Task
}
