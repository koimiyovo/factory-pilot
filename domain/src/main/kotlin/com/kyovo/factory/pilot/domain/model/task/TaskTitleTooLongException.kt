package com.kyovo.factory.pilot.domain.model.task

import com.kyovo.factory.pilot.domain.model.error.InvalidValueException

class TaskTitleTooLongException : InvalidValueException("The title must not exceed ${TaskTitle.MAX_LENGTH} characters.")
