package com.kyovo.factory.pilot.domain.model.task

import com.kyovo.factory.pilot.domain.model.error.InvalidValueException

class BlankTaskDescriptionException : InvalidValueException("The description must not be blank.")
