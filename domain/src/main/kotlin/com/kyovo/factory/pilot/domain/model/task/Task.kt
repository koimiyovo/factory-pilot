package com.kyovo.factory.pilot.domain.model.task

data class Task(
    val id: TaskId,
    val title: TaskTitle,
    val description: TaskDescription?,
    val createdAt: Timestamp,
    val updatedAt: Timestamp,
    val completedAt: Timestamp?,
) {
    fun complete(at: Timestamp): Task {
        if (completedAt != null) {
            return this
        }
        return copy(completedAt = at)
    }

    fun update(title: TaskTitle, description: TaskDescription?, at: Timestamp): Task {
        return copy(title = title, description = description, updatedAt = at)
    }
}
