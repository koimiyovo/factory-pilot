package com.kyovo.factory.pilot.infrastructure.api

import kotlinx.serialization.Serializable

@Serializable(with = CompletionTimeResponseSerializer::class)
data class CompletionTimeResponse(val value: String?)
