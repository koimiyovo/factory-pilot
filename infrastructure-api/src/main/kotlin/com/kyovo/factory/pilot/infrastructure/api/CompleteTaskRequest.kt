package com.kyovo.factory.pilot.infrastructure.api

import kotlinx.serialization.Serializable

@Serializable
data class CompleteTaskRequest(val completed: Boolean?)
