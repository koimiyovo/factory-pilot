package com.kyovo.factory.pilot.domain.port.secondary

import com.kyovo.factory.pilot.domain.model.task.TaskId

fun interface TaskIdGenerator {
    fun nextId(): TaskId
}
