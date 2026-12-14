package com.kyovo.factory.pilot.infrastructure.api

import kotlinx.serialization.Serializable

@Serializable
data class TaskResponse(
    val id: String,
    val title: String,
    val description: String?,
    val createdAt: String,
    val updatedAt: String,
    val completedAt: CompletionTimeResponse,
)
