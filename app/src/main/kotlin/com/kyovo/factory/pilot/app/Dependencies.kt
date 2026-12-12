package com.kyovo.factory.pilot.app

import com.kyovo.factory.pilot.application.CheckHealth
import com.kyovo.factory.pilot.application.CreateTask

data class Dependencies(val checkHealth: CheckHealth, val createTask: CreateTask)
