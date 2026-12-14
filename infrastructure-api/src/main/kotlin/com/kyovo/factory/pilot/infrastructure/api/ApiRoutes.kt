package com.kyovo.factory.pilot.infrastructure.api

import io.ktor.server.routing.Route
import io.ktor.server.routing.route

val versionedApiPath: Regex = Regex("^/api/v[1-9][0-9]*/.+")

val technicalPaths: Set<String> = setOf("/health")

fun Route.apiRoutes(dependencies: ApiDependencies) {
    route(apiVersion(1)) {
        taskRoutes(
            dependencies.createTask,
            dependencies.listTasks,
            dependencies.completeTask,
            dependencies.updateTask,
        )
        deleteTaskRoute(dependencies.deleteTask)
    }
}

fun apiVersion(version: Int): String {
    return "/api/v$version"
}
