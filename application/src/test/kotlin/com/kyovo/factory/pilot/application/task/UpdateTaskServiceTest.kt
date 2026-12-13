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
    fun `given a completed task when updating it then the new text is saved and the dates are kept`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), TaskDescription("Old"), createdAt, completedAt))

        // When
        val task = UpdateTaskService(repository).execute(UpdateTaskCommand(id, TaskTitle("Buy bread"), null))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy bread"), null, createdAt, completedAt))
        assertThat(repository.saved).containsExactly(task)
    }

    @Test
    fun `given the same update twice when updating then the result is identical`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), null, createdAt, null))
        val service = UpdateTaskService(repository)
        val command = UpdateTaskCommand(id, TaskTitle("Buy bread"), TaskDescription("Whole grain"))

        // When
        val first = service.execute(command)
        val second = service.execute(command)

        // Then
        assertThat(second).isEqualTo(first)
    }

    @Test
    fun `given an unknown id when updating then the task is not found`() {
        // Given
        val service = UpdateTaskService(StubRepository(null))

        val command = UpdateTaskCommand(TaskId(UUID.randomUUID()), TaskTitle("Buy bread"), null)

        // When
        val update = { service.execute(command) }

        // Then
        assertThatThrownBy { update() }
            .isInstanceOf(TaskNotFoundException::class.java)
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
