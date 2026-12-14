package com.kyovo.factory.pilot.domain.port.primary

fun interface DeleteTaskUseCase {
    fun execute(command: DeleteTaskCommand)
}
