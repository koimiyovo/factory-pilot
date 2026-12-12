package com.kyovo.factory.pilot.domain.port.primary

import com.kyovo.factory.pilot.domain.model.health.HealthStatus

fun interface CheckHealthUseCase {
    fun execute(): HealthStatus
}
