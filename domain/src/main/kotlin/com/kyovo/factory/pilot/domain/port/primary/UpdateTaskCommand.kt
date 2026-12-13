package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.task.TaskDescription
import com.kyovo.factory.pilot.domain.model.task.TaskId
import com.kyovo.factory.pilot.domain.model.task.TaskTitle

data class UpdateTaskCommand(val id: TaskId, val title: TaskTitle, val description: TaskDescription?)
