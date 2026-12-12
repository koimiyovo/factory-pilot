package com.kyovo.factory.pilot.domain.model.task

@JvmInline
value class TaskTitle private constructor(val value: String) {
    init {
        if (value.isEmpty()) {
            throw BlankTaskTitleException()
        }
        if (value.length > MAX_LENGTH) {
            throw TaskTitleTooLongException()
        }
    }

    companion object {
        const val MAX_LENGTH = 200

        operator fun invoke(raw: String): TaskTitle {
            return TaskTitle(raw.trim())
        }
    }
}
