package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskDescription
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.model.task.Timestamp
import com.kyovo.factory.pilot.domain.port.primary.UpdateTaskCommand
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class UpdateTaskServiceTest {
    private val createdAt = Timestamp(Instant.parse("2026-01-02T03:04:05Z"))
    private val completedAt = Timestamp(Instant.parse("2026-01-03T00:00:00Z"))

    @Test
    fun `given a completed task when updating it then the new title and description are saved and the other fields are intact`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), null, createdAt, completedAt))

        // When
        val task = UpdateTaskService(repository).execute(UpdateTaskCommand(id, TaskTitle("Buy oat milk"), TaskDescription("Two liters")))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy oat milk"), TaskDescription("Two liters"), createdAt, completedAt))
        assertThat(repository.saved).containsExactly(task)
    }

    @Test
    fun `given a task with a description when updating it without description then the description is removed`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), TaskDescription("Two liters"), createdAt, null))

        // When
        val task = UpdateTaskService(repository).execute(UpdateTaskCommand(id, TaskTitle("Buy milk"), null))

        // Then
        assertThat(task.description).isNull()
    }

    @Test
    fun `given an unknown id when updating then the task is not found and nothing is saved`() {
        // Given
        val repository = StubRepository(null)

        // When
        val service = UpdateTaskService(repository)

        // Then
        assertThatThrownBy { service.execute(UpdateTaskCommand(TaskId(UUID.randomUUID()), TaskTitle("Buy milk"), null)) }
            .isInstanceOf(TaskNotFoundException::class.java)
        assertThat(repository.saved).isEmpty()
    }

    private class StubRepository(private val existing: Task?) : TaskRepository {
        val saved = mutableListOf<Task>()

        override fun save(task: Task) {
            saved.add(task)
        }

        override fun findAll(): List<Task> {
            return saved
        }

        override fun findById(id: TaskId): Task? {
            return existing
        }
    }
}
