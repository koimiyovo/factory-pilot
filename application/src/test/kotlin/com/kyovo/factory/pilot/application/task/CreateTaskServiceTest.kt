package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskDescription
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.model.task.Timestamp
import com.kyovo.factory.pilot.domain.port.primary.CreateTaskCommand
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class CreateTaskServiceTest {
    @Test
    fun `given a valid title when creating a task then it is saved uncompleted with the generated id and the clock time`() {
        // Given
        val repository = RecordingRepository()
        val id = TaskId(UUID.randomUUID())
        val createdAt = Timestamp(Instant.parse("2026-01-02T03:04:05Z"))
        val service = CreateTaskService(repository, { id }, { createdAt })

        // When
        val task = service.execute(CreateTaskCommand(TaskTitle("Buy milk"), null))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy milk"), null, createdAt, createdAt, null))
        assertThat(repository.saved).containsExactly(task)
    }

    @Test
    fun `given a description when creating a task then it is saved with the description`() {
        // Given
        val repository = RecordingRepository()
        val id = TaskId(UUID.randomUUID())
        val createdAt = Timestamp(Instant.parse("2026-01-02T03:04:05Z"))
        val service = CreateTaskService(repository, { id }, { createdAt })
        val description = TaskDescription("Two litres")

        // When
        val task = service.execute(CreateTaskCommand(TaskTitle("Buy milk"), description))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy milk"), description, createdAt, createdAt, null))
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

        override fun delete(id: TaskId) {
            throw UnsupportedOperationException()
        }
    }
}
