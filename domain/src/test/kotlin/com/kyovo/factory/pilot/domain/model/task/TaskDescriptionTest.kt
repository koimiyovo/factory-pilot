package com.kyovo.factory.pilot.domain.model.task

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.assertj.core.api.ThrowableAssert.ThrowingCallable
import org.junit.jupiter.api.Test

class TaskDescriptionTest {
    @Test
    fun `given a description surrounded by spaces when building it from raw text then the spaces are dropped`() {
        // When
        val description = TaskDescription("  Two litres  ")

        // Then
        assertThat(description.value).isEqualTo("Two litres")
    }

    @Test
    fun `given an empty value when building a description then it is rejected as blank`() {
        // When
        val creation = ThrowingCallable { TaskDescription("") }

        // Then
        assertThatThrownBy(creation).isInstanceOf(BlankTaskDescriptionException::class.java)
    }

    @Test
    fun `given spaces only when building a description then it is rejected as blank`() {
        // When
        val creation = ThrowingCallable { TaskDescription("   ") }

        // Then
        assertThatThrownBy(creation).isInstanceOf(BlankTaskDescriptionException::class.java)
    }

    @Test
    fun `given 1000 characters when building a description then it is valid`() {
        // When
        val description = TaskDescription("a".repeat(1000))

        // Then
        assertThat(description.value).hasSize(1000)
    }

    @Test
    fun `given 1001 characters when building a description then it is rejected as too long`() {
        // When
        val creation = ThrowingCallable { TaskDescription("a".repeat(1001)) }

        // Then
        assertThatThrownBy(creation).isInstanceOf(TaskDescriptionTooLongException::class.java)
    }
}
