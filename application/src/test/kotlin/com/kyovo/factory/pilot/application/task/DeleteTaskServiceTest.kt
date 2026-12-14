package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.model.task.Timestamp
import com.kyovo.factory.pilot.domain.port.primary.DeleteTaskCommand
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class DeleteTaskServiceTest {
    @Test
    fun `given an existing task when deleting it then it is removed from the repository`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val timestamp = Timestamp(Instant.parse("2026-01-02T03:04:05Z"))
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), null, timestamp, timestamp, null))

        // When
        DeleteTaskService(repository).execute(DeleteTaskCommand(id))

        // Then
        assertThat(repository.deleted).containsExactly(id)
    }

    @Test
    fun `given an unknown id when deleting then the task is not found and nothing is deleted`() {
        // Given
        val repository = StubRepository(null)

        // When
        val service = DeleteTaskService(repository)

        // Then
        assertThatThrownBy { service.execute(DeleteTaskCommand(TaskId(UUID.randomUUID()))) }
            .isInstanceOf(TaskNotFoundException::class.java)
        assertThat(repository.deleted).isEmpty()
    }

    private class StubRepository(private val existing: Task?) : TaskRepository {
        val deleted = mutableListOf<TaskId>()

        override fun save(task: Task) {
            throw UnsupportedOperationException()
        }

        override fun findAll(): List<Task> {
            return emptyList()
        }

        override fun findById(id: TaskId): Task? {
            return existing
        }

        override fun delete(id: TaskId) {
            deleted.add(id)
        }
    }
}
