package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.task.TaskTitle

data class CreateTaskCommand(val title: TaskTitle)
