package com.kyovo.factory.pilot.infrastructure.api

import kotlinx.serialization.Serializable

@Serializable
data class CreateTaskRequest(val title: String?, val description: String?)
