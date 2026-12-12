package com.kyovo.factory.pilot.infrastructure.task

import com.kyovo.factory.pilot.domain.Task
import com.kyovo.factory.pilot.domain.TaskTitle
import com.kyovo.factory.pilot.domain.TaskTitleResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID
import java.util.concurrent.Executors

class InMemoryTaskRepositoryTest {
    @Test
    fun `given saved tasks when finding all then they come back in insertion order`() {
        // Given
        val repository = InMemoryTaskRepository()
        val tasks = (1..5).map { aTask("task $it") }
        tasks.forEach { repository.save(it) }

        // When
        val found = repository.findAll()

        // Then
        assertThat(found).isEqualTo(tasks)
    }

    @Test
    fun `given concurrent saves when finding all then no task is lost`() {
        // Given
        val repository = InMemoryTaskRepository()
        val pool = Executors.newFixedThreadPool(8)

        // When
        val futures = (1..500).map { pool.submit { repository.save(aTask("task $it")) } }
        futures.forEach { it.get() }
        pool.shutdown()

        // Then
        assertThat(repository.findAll()).hasSize(500)
    }

    private fun aTask(title: String): Task {
        val valid = TaskTitle.of(title) as TaskTitleResult.Valid
        return Task(UUID.randomUUID(), valid.title, false)
    }
}
