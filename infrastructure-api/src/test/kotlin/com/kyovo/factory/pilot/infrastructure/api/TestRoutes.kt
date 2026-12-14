package com.kyovo.factory.pilot.infrastructure.api

const val HEALTH_PATH: String = "/health"

const val TASKS_PATH: String = "/api/v1/tasks"

fun taskCompletionPath(id: String): String {
    return "${taskPath(id)}/completion"
}

fun taskPath(id: String): String {
    return "$TASKS_PATH/$id"
}
