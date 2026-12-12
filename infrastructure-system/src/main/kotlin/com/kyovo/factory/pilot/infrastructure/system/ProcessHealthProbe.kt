package com.kyovo.factory.pilot.infrastructure.system

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.port.secondary.HealthProbe

class ProcessHealthProbe : HealthProbe {
    override fun status(): HealthStatus {
        return HealthStatus.UP
    }
}
