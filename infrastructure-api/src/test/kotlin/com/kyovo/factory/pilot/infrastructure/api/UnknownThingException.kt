package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.error.NotFoundException

class UnknownThingException : NotFoundException("Thing 42 does not exist.")
