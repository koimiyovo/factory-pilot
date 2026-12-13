package com.kyovo.factory.pilot.infrastructure.system

import com.kyovo.factory.pilot.domain.model.task.Timestamp
import com.kyovo.factory.pilot.domain.port.secondary.Clock
import java.time.Instant

class SystemClock : Clock {
    override fun now(): Timestamp {
        return Timestamp(Instant.now())
    }
}
