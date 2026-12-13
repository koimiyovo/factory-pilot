package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskDescription
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskCommand
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

class CreateTaskServiceTest {
    @Test
    fun `given a valid title when creating a task then it is saved uncompleted with the generated id`() {
        // Given
        val repository = RecordingRepository()
        val id = TaskId(UUID.randomUUID())
        val service = CreateTaskService(repository) { id }

        // When
        val task = service.execute(CreateTaskCommand(TaskTitle("Buy milk"), null))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy milk"), null, false))
        assertThat(repository.saved).containsExactly(task)
    }

    @Test
    fun `given a description when creating a task then it is saved with the description`() {
        // Given
        val repository = RecordingRepository()
        val id = TaskId(UUID.randomUUID())
        val service = CreateTaskService(repository) { id }
        val description = TaskDescription("Two litres")

        // When
        val task = service.execute(CreateTaskCommand(TaskTitle("Buy milk"), description))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy milk"), description, false))
        assertThat(repository.saved).containsExactly(task)
    }

    private class RecordingRepository : TaskRepository {
        val saved = mutableListOf<Task>()

        override fun save(task: Task) {
            saved.add(task)
        }

        override fun findAll(): List<Task> {
            return saved
        }

        override fun findById(id: TaskId): Task? {
            return saved.firstOrNull { it.id == id }
        }
    }
}
