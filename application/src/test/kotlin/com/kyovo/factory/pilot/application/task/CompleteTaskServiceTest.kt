package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.model.task.Timestamp
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskCommand
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class CompleteTaskServiceTest {
    private val createdAt = Timestamp(Instant.parse("2026-01-02T03:04:05Z"))
    private val completionTime = Timestamp(Instant.parse("2026-01-03T00:00:00Z"))

    @Test
    fun `given an uncompleted task when completing it then it is saved and returned completed at the clock time`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), null, createdAt, createdAt, null))

        // When
        val task = CompleteTaskService(repository) { completionTime }.execute(CompleteTaskCommand(id))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy milk"), null, createdAt, createdAt, completionTime))
        assertThat(repository.saved).containsExactly(task)
    }

    @Test
    fun `given a completed task when completing it again then the original completion time is kept`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), null, createdAt, createdAt, completionTime))
        val laterTime = Timestamp(Instant.parse("2026-02-01T00:00:00Z"))

        // When
        val task = CompleteTaskService(repository) { laterTime }.execute(CompleteTaskCommand(id))

        // Then
        assertThat(task.completedAt).isEqualTo(completionTime)
    }

    @Test
    fun `given an unknown id when completing then the task is not found`() {
        // Given
        val repository = StubRepository(null)

        // When
        val service = CompleteTaskService(repository) { completionTime }

        // Then
        assertThatThrownBy { service.execute(CompleteTaskCommand(TaskId(UUID.randomUUID()))) }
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

        override fun delete(id: TaskId) {
            throw UnsupportedOperationException()
        }
    }
}
