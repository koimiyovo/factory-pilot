package com.kyovo.factory.pilot.application.port

import com.kyovo.factory.pilot.domain.HealthStatus

fun interface HealthProbe {
    fun status(): HealthStatus
}
