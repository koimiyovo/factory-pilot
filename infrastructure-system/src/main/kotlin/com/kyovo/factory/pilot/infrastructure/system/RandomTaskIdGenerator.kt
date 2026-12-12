package com.kyovo.factory.pilot.infrastructure.system

import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.port.secondary.TaskIdGenerator
import java.util.UUID

class RandomTaskIdGenerator : TaskIdGenerator {
    override fun nextId(): TaskId {
        return TaskId(UUID.randomUUID())
    }
}
