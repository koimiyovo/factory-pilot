package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.task.TaskId

data class CompleteTaskCommand(val id: TaskId)
