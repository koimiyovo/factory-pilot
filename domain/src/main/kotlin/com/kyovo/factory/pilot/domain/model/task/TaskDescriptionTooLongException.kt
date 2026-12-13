package com.kyovo.factory.pilot.domain.model.task

import com.kyovo.factory.pilot.domain.model.error.InvalidValueException

class TaskDescriptionTooLongException :
    InvalidValueException("The description must not exceed ${TaskDescription.MAX_LENGTH} characters.")
