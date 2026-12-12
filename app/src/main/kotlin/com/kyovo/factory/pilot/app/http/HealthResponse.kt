package com.kyovo.factory.pilot.app.http

import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(val status: String)
