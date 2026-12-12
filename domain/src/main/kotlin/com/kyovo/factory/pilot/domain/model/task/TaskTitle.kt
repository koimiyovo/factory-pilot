package com.kyovo.factory.pilot.domain.model.task

@JvmInline
value class TaskTitle(val value: String) {
    init {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) {
            throw BlankTaskTitleException()
        }
        if (trimmed.length > MAX_LENGTH) {
            throw TaskTitleTooLongException()
        }
    }

    companion object {
        const val MAX_LENGTH = 200

        fun trimmed(raw: String): TaskTitle {
            return TaskTitle(raw.trim())
        }
    }
}
