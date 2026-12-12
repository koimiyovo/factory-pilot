package com.kyovo.factory.pilot.domain.model.error

sealed class DomainException(message: String) : RuntimeException(message)
