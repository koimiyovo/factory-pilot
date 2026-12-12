package com.kyovo.factory.pilot.application

import com.kyovo.factory.pilot.application.port.TaskRepository
import com.kyovo.factory.pilot.domain.Task
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CreateTaskTest {
    @Test
    fun `given a valid title when creating a task then it is saved uncompleted with the trimmed title`() {
        // Given
        val repository = RecordingRepository()

        // When
        val result = CreateTask(repository).execute("  Buy milk ")

        // Then
        val created = result as CreateTaskResult.Created
        assertThat(created.task.title.value).isEqualTo("Buy milk")
        assertThat(created.task.completed).isFalse()
        assertThat(repository.saved).containsExactly(created.task)
    }

    @Test
    fun `given a blank title when creating a task then nothing is saved`() {
        // Given
        val repository = RecordingRepository()

        // When
        val result = CreateTask(repository).execute("   ")

        // Then
        assertThat(result).isEqualTo(CreateTaskResult.BlankTitle)
        assertThat(repository.saved).isEmpty()
    }

    @Test
    fun `given a too long title when creating a task then nothing is saved`() {
        // Given
        val repository = RecordingRepository()

        // When
        val result = CreateTask(repository).execute("a".repeat(201))

        // Then
        assertThat(result).isEqualTo(CreateTaskResult.TitleTooLong)
        assertThat(repository.saved).isEmpty()
    }

    private class RecordingRepository : TaskRepository {
        val saved = mutableListOf<Task>()

        override fun save(task: Task) {
            saved.add(task)
        }

        override fun findAll(): List<Task> {
            return saved
        }
    }
}
