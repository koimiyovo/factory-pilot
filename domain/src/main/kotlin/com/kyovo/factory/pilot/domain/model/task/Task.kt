package com.kyovo.factory.pilot.domain.model.task

data class Task(
    val id: TaskId,
    val title: TaskTitle,
    val description: TaskDescription?,
    val createdAt: Timestamp,
    val completedAt: Timestamp?,
) {
    fun complete(at: Timestamp): Task {
        if (completedAt != null) {
            return this
        }
        return copy(completedAt = at)
    }

    fun update(newTitle: TaskTitle, newDescription: TaskDescription?): Task {
        return copy(title = newTitle, description = newDescription)
    }
}
