package com.kyovo.factory.pilot.domain.model.task

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.*

class TaskTest {
    private val createdAt = Timestamp(Instant.parse("2026-01-01T10:00:00Z"))
    private val firstCompletion = Timestamp(Instant.parse("2026-01-02T10:00:00Z"))
    private val updateTime = Timestamp(Instant.parse("2026-01-04T10:00:00Z"))
    private val laterCompletion = Timestamp(Instant.parse("2026-01-03T10:00:00Z"))

    @Test
    fun `given an uncompleted task when completing it then it is completed at that time`() {
        // Given
        val task = uncompletedTask()

        // When
        val completed = task.complete(firstCompletion)

        // Then
        assertThat(completed.completedAt).isEqualTo(firstCompletion)
    }

    @Test
    fun `given a completed task when completing it again then the original completion time is kept`() {
        // Given
        val task = uncompletedTask().complete(firstCompletion)

        // When
        val completedAgain = task.complete(laterCompletion)

        // Then
        assertThat(completedAgain.completedAt).isEqualTo(firstCompletion)
    }

    @Test
    fun `given a completed task when rewriting it then title, description and update time change and the other dates are kept`() {
        // Given
        val task = uncompletedTask().complete(firstCompletion)

        // When
        val rewritten = task.update(TaskTitle("Buy bread"), TaskDescription("Whole grain"), updateTime)

        // Then
        assertThat(rewritten).isEqualTo(
            task.copy(title = TaskTitle("Buy bread"), description = TaskDescription("Whole grain"), updatedAt = updateTime),
        )
    }

    @Test
    fun `given a described task when rewriting it without description then the description is cleared`() {
        // Given
        val task = uncompletedTask().update(TaskTitle("Buy milk"), TaskDescription("Semi-skimmed"), updateTime)

        // When
        val rewritten = task.update(TaskTitle("Buy milk"), null, updateTime)

        // Then
        assertThat(rewritten.description).isNull()
    }

    @Test
    fun `given an uncompleted task when completing it then the update time is unchanged`() {
        // Given
        val task = uncompletedTask().update(TaskTitle("Buy milk"), null, updateTime)

        // When
        val completed = task.complete(firstCompletion)

        // Then
        assertThat(completed.updatedAt).isEqualTo(updateTime)
    }

    @Test
    fun `given a task when rewriting it with identical text then the update time still changes`() {
        // Given
        val task = uncompletedTask()

        // When
        val rewritten = task.update(task.title, task.description, updateTime)

        // Then
        assertThat(rewritten.updatedAt).isEqualTo(updateTime)
    }

    private fun uncompletedTask(): Task {
        return Task(TaskId(UUID.randomUUID()), TaskTitle("Buy milk"), null, createdAt, createdAt, null)
    }
}
