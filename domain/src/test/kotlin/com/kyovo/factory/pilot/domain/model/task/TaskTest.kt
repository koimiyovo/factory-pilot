package com.kyovo.factory.pilot.domain.model.task

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class TaskTest {
    private val createdAt = Timestamp(Instant.parse("2026-01-01T10:00:00Z"))
    private val firstCompletion = Timestamp(Instant.parse("2026-01-02T10:00:00Z"))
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

    private fun uncompletedTask(): Task {
        return Task(TaskId(UUID.randomUUID()), TaskTitle("Buy milk"), null, createdAt, null)
    }
}
