package com.kyovo.factory.pilot.domain.port.secondary

import com.kyovo.factory.pilot.domain.model.health.HealthStatus

fun interface HealthProbe {
    fun status(): HealthStatus
}
