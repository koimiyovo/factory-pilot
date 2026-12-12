package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.error.ConflictException

class ThingAlreadyExistsException : ConflictException("Thing 42 already exists.")
