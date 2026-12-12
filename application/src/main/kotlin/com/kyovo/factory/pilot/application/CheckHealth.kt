package com.kyovo.factory.pilot.application

import com.kyovo.factory.pilot.application.port.HealthProbe
import com.kyovo.factory.pilot.domain.HealthStatus

class CheckHealth(private val probe: HealthProbe) {
    fun execute(): HealthStatus {
        return probe.status()
    }
}
