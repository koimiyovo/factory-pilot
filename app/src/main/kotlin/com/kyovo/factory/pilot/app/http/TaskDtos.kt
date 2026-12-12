package com.kyovo.factory.pilot.app.http

import kotlinx.serialization.Serializable

@Serializable
data class CreateTaskRequest(val title: String?)

@Serializable
data class TaskResponse(val id: String, val title: String, val completed: Boolean)
