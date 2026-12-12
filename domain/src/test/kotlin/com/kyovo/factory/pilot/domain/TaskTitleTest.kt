package com.kyovo.factory.pilot.domain

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class TaskTitleTest {
    @Test
    fun `given a title surrounded by spaces when creating it then it is trimmed`() {
        // When
        val result = TaskTitle.of("  Buy milk  ")

        // Then
        assertThat(result).isEqualTo(TaskTitleResult.Valid(validTitle("Buy milk")))
    }

    @Test
    fun `given an empty title when creating it then it is blank`() {
        // When
        val result = TaskTitle.of("")

        // Then
        assertThat(result).isEqualTo(TaskTitleResult.Blank)
    }

    @Test
    fun `given a title of spaces only when creating it then it is blank`() {
        // When
        val result = TaskTitle.of("   ")

        // Then
        assertThat(result).isEqualTo(TaskTitleResult.Blank)
    }

    @Test
    fun `given a title of 200 characters when creating it then it is valid`() {
        // Given
        val raw = "a".repeat(200)

        // When
        val result = TaskTitle.of(raw)

        // Then
        assertThat(result).isEqualTo(TaskTitleResult.Valid(validTitle(raw)))
    }

    @Test
    fun `given a title of 201 characters when creating it then it is too long`() {
        // When
        val result = TaskTitle.of("a".repeat(201))

        // Then
        assertThat(result).isEqualTo(TaskTitleResult.TooLong)
    }

    @Test
    fun `given 200 characters padded with spaces when creating it then it is valid`() {
        // When
        val result = TaskTitle.of(" " + "a".repeat(200) + " ")

        // Then
        assertThat(result).isInstanceOf(TaskTitleResult.Valid::class.java)
    }

    private fun validTitle(raw: String): TaskTitle {
        val result = TaskTitle.of(raw) as TaskTitleResult.Valid
        return result.title
    }
}
