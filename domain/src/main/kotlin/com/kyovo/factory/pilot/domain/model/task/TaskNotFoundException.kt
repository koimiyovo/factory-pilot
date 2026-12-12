package com.kyovo.factory.pilot.domain.model.task

import com.kyovo.factory.pilot.domain.model.error.NotFoundException

class TaskNotFoundException(id: TaskId) : NotFoundException("Task ${id.value} does not exist.")
