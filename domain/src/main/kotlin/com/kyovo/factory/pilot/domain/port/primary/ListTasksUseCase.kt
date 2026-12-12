package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.task.Task

fun interface ListTasksUseCase {
    fun execute(): List<Task>
}
