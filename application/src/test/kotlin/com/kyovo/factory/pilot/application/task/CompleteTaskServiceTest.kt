package com.kyovo.factory.pilot.application.task

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskNotFoundException
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
import com.kyovo.factory.pilot.domain.port.primary.CompleteTaskCommand
import com.kyovo.factory.pilot.domain.port.secondary.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.util.UUID

class CompleteTaskServiceTest {
    @Test
    fun `given an uncompleted task when completing it then the completed task is saved and returned`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), null, false))

        // When
        val task = CompleteTaskService(repository).execute(CompleteTaskCommand(id))

        // Then
        assertThat(task).isEqualTo(Task(id, TaskTitle("Buy milk"), null, true))
        assertThat(repository.saved).containsExactly(task)
    }

    @Test
    fun `given a completed task when completing it again then it stays completed`() {
        // Given
        val id = TaskId(UUID.randomUUID())
        val repository = StubRepository(Task(id, TaskTitle("Buy milk"), null, true))

        // When
        val task = CompleteTaskService(repository).execute(CompleteTaskCommand(id))

        // Then
        assertThat(task.completed).isTrue()
    }

    @Test
    fun `given an unknown id when completing then the task is not found`() {
        // Given
        val repository = StubRepository(null)

        // When
        val service = CompleteTaskService(repository)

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
    }
}
