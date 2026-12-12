package com.kyovo.factory.pilot.application.health

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.port.primary.CheckHealthUseCase
import com.kyovo.factory.pilot.domain.port.secondary.HealthProbe

class CheckHealthService(private val probe: HealthProbe) : CheckHealthUseCase {
    override fun execute(): HealthStatus {
        return probe.status()
    }
}
