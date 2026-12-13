package com.kyovo.factory.pilot.domain.port.secondary

import com.kyovo.factory.pilot.domain.model.task.Timestamp

fun interface Clock {
    fun now(): Timestamp
}
