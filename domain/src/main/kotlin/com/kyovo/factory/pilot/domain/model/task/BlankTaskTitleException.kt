package com.kyovo.factory.pilot.domain.model.task

import com.kyovo.factory.pilot.domain.model.error.InvalidValueException

class BlankTaskTitleException : InvalidValueException("The title must not be blank.")
