package com.kyovo.factory.pilot.domain.model.task

@JvmInline
value class TaskDescription private constructor(val value: String) {
    init {
        if (value.isEmpty()) {
            throw BlankTaskDescriptionException()
        }
        if (value.length > MAX_LENGTH) {
            throw TaskDescriptionTooLongException()
        }
    }

    companion object {
        const val MAX_LENGTH = 1000

        operator fun invoke(raw: String): TaskDescription {
            return TaskDescription(raw.trim())
        }
    }
}
