package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.error.InvalidValueException

class InvalidThingNameException : InvalidValueException("A thing name cannot be blank.")
