package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.error.DomainException
import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import com.kyovo.factory.pilot.domain.port.primary.CheckHealthUseCase
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class DomainErrorMappingTest {
    @Test
    fun `given a use case rejecting an invalid value when calling the route then it answers bad request`() {
        testApplication {
            // Given
            routeThrowing(InvalidThingNameException())

            // When
            val response = client.get(THING_PATH)

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
        }
    }

    @Test
    fun `given a use case not finding a resource when calling the route then it answers a not found problem with the domain message`() {
        testApplication {
            // Given
            routeThrowing(UnknownThingException())

            // When
            val response = client.get(THING_PATH)

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
            assertThat(response.headers["Content-Type"]).startsWith("application/problem+json")
            assertThat(response.bodyAsText()).contains("Thing 42 does not exist.")
        }
    }

    @Test
    fun `given a use case detecting a conflict when calling the route then it answers conflict`() {
        testApplication {
            // Given
            routeThrowing(ThingAlreadyExistsException())

            // When
            val response = client.get(THING_PATH)

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.Conflict)
        }
    }

    private fun ApplicationTestBuilder.routeThrowing(exception: DomainException) {
        application {
            configureApi(apiDependenciesReporting(HealthStatus.UP))
            routing {
                get(THING_PATH) {
                    throw exception
                }
            }
        }
    }

    private companion object {
        const val THING_PATH = "/api/v1/things/42"
    }
}
