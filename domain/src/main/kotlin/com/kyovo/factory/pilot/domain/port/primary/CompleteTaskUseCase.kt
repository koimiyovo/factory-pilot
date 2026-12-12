package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.task.Task

fun interface CompleteTaskUseCase {
    fun execute(command: CompleteTaskCommand): Task
}
