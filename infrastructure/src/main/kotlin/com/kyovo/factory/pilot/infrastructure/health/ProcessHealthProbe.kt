package com.kyovo.factory.pilot.infrastructure.health

import com.kyovo.factory.pilot.application.port.HealthProbe
import com.kyovo.factory.pilot.domain.HealthStatus

class ProcessHealthProbe : HealthProbe {
    override fun status(): HealthStatus {
        return HealthStatus.UP
    }
}
