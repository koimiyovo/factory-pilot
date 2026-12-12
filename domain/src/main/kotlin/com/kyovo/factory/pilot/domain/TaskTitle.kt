package com.kyovo.factory.pilot.domain

sealed interface TaskTitleResult {
    data class Valid(val title: TaskTitle) : TaskTitleResult

    data object Blank : TaskTitleResult

    data object TooLong : TaskTitleResult
}

@JvmInline
value class TaskTitle private constructor(val value: String) {
    companion object {
        const val MAX_LENGTH = 200

        fun of(raw: String): TaskTitleResult {
            val trimmed = raw.trim()
            return when {
                trimmed.isEmpty() -> TaskTitleResult.Blank
                trimmed.length > MAX_LENGTH -> TaskTitleResult.TooLong
                else -> TaskTitleResult.Valid(TaskTitle(trimmed))
            }
        }
    }
}
