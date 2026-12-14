package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.model.task.Timestamp
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class ListTasksServiceTest {
    @Test
    fun `given no task when listing then the list is empty`() {
        // Given
        val service = ListTasksService(RepositoryHolding(emptyList()))

        // When
        val tasks = service.execute()

        // Then
        assertThat(tasks).isEmpty()
    }

    @Test
    fun `given stored tasks when listing then they are returned in the repository order`() {
        // Given
        val stored = listOf("A", "B", "C").map {
            Task(TaskId(UUID.randomUUID()), TaskTitle(it), null, Timestamp(Instant.EPOCH), Timestamp(Instant.EPOCH), null)
        }
        val service = ListTasksService(RepositoryHolding(stored))

        // When
        val tasks = service.execute()

        // Then
        assertThat(tasks).isEqualTo(stored)
    }

    private class RepositoryHolding(private val tasks: List<Task>) : TaskRepository {
        override fun save(task: Task) {
            throw UnsupportedOperationException()
        }

        override fun findAll(): List<Task> {
            return tasks
        }

        override fun findById(id: TaskId): Task? {
            throw UnsupportedOperationException()
        }

        override fun delete(id: TaskId) {
            throw UnsupportedOperationException()
        }
    }
}
