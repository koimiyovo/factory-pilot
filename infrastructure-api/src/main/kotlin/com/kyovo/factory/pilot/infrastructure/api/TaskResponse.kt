package com.kyovo.factory.pilot.infrastructure.api

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class TaskResponse(val id: String, val title: String, val description: String?, val createdAt: String, val completedAt: JsonElement)
