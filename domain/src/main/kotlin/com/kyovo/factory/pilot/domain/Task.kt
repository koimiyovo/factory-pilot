package com.kyovo.factory.pilot.domain

import java.util.UUID

data class Task(val id: UUID, val title: TaskTitle, val completed: Boolean)
