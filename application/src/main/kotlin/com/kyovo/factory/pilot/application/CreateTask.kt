package com.kyovo.factory.pilot.application

import com.kyovo.factory.pilot.application.port.TaskRepository
import com.kyovo.factory.pilot.domain.Task
import com.kyovo.factory.pilot.domain.TaskTitle
import com.kyovo.factory.pilot.domain.TaskTitleResult
import java.util.UUID

sealed interface CreateTaskResult {
    data class Created(val task: Task) : CreateTaskResult

    data object BlankTitle : CreateTaskResult

    data object TitleTooLong : CreateTaskResult
}

class CreateTask(private val repository: TaskRepository) {
    fun execute(rawTitle: String): CreateTaskResult {
        return when (val result = TaskTitle.of(rawTitle)) {
            TaskTitleResult.Blank -> CreateTaskResult.BlankTitle

            TaskTitleResult.TooLong -> CreateTaskResult.TitleTooLong

            is TaskTitleResult.Valid -> {
                val task = Task(UUID.randomUUID(), result.title, false)
                repository.save(task)
                CreateTaskResult.Created(task)
            }
        }
    }
}
