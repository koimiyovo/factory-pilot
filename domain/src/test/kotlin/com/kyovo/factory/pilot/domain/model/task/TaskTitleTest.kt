package com.kyovo.factory.pilot.domain.model.task

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.assertj.core.api.ThrowableAssert.ThrowingCallable
import org.junit.jupiter.api.Test

class TaskTitleTest {
    @Test
    fun `given a title surrounded by spaces when building it from trimmed text then the spaces are dropped`() {
        // When
        val title = TaskTitle.trimmed("  Buy milk  ")

        // Then
        assertThat(title.value).isEqualTo("Buy milk")
    }

    @Test
    fun `given an empty value when building a title then it is rejected as blank`() {
        // When
        val creation = ThrowingCallable { TaskTitle.trimmed("") }

        // Then
        assertThatThrownBy(creation).isInstanceOf(BlankTaskTitleException::class.java)
    }

    @Test
    fun `given spaces only when building a title then it is rejected as blank`() {
        // When
        val creation = ThrowingCallable { TaskTitle.trimmed("   ") }

        // Then
        assertThatThrownBy(creation).isInstanceOf(BlankTaskTitleException::class.java)
    }

    @Test
    fun `given 200 characters when building a title then it is valid`() {
        // When
        val title = TaskTitle.trimmed("a".repeat(200))

        // Then
        assertThat(title.value).hasSize(200)
    }

    @Test
    fun `given 201 characters when building a title then it is rejected as too long`() {
        // When
        val creation = ThrowingCallable { TaskTitle.trimmed("a".repeat(201)) }

        // Then
        assertThatThrownBy(creation).isInstanceOf(TaskTitleTooLongException::class.java)
    }

    @Test
    fun `given 200 characters padded with spaces when building it from trimmed text then it is valid`() {
        // When
        val title = TaskTitle.trimmed(" " + "a".repeat(200) + " ")

        // Then
        assertThat(title.value).hasSize(200)
    }
}
