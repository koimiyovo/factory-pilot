package com.kyovo.factory.pilot.domain.model.task

data class Task(val id: TaskId, val title: TaskTitle, val description: TaskDescription?, val completed: Boolean) {
    fun complete(): Task {
        return copy(completed = true)
    }
}
