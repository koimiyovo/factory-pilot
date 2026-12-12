package com.kyovo.factory.pilot.infrastructure.persistence

import com.kyovo.factory.pilot.domain.model.task.Task
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskTitle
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
    fun `given concurrent saves when finding all then no task is lost or duplicated`() {
        // Given
        val repository = InMemoryTaskRepository()
        val pool = Executors.newFixedThreadPool(8)

        // When
        val futures = (1..500).map { pool.submit { repository.save(aTask("task $it")) } }
        futures.forEach { it.get() }
        pool.shutdown()

        // Then
        assertThat(repository.findAll()).hasSize(500).doesNotHaveDuplicates()
    }

    private fun aTask(title: String): Task {
        return Task(TaskId(UUID.randomUUID()), TaskTitle(title), false)
    }
}
