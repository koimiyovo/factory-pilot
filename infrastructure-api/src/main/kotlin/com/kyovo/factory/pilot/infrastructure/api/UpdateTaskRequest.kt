package com.kyovo.factory.pilot.infrastructure.api

import kotlinx.serialization.Serializable

@Serializable
data class UpdateTaskRequest(val title: String?, val description: String?)
