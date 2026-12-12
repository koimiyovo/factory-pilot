package com.kyovo.factory.pilot.app

import com.kyovo.factory.pilot.application.CheckHealth
import com.kyovo.factory.pilot.application.CreateTask
import com.kyovo.factory.pilot.application.port.HealthProbe
import com.kyovo.factory.pilot.domain.HealthStatus
import com.kyovo.factory.pilot.infrastructure.task.InMemoryTaskRepository
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class HealthRouteTest {
    @Test
    fun `given a healthy service when calling health then it answers ok with status up`() {
        testApplication {
            // Given
            application { configure(dependenciesReporting(HealthStatus.UP)) }

            // When
            val response = client.get("/health")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).isEqualTo("""{"status":"UP"}""")
        }
    }

    @Test
    fun `given an unhealthy service when calling health then it answers service unavailable`() {
        testApplication {
            // Given
            application { configure(dependenciesReporting(HealthStatus.DOWN)) }

            // When
            val response = client.get("/health")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.ServiceUnavailable)
        }
    }

    @Test
    fun `when calling an unknown route then it answers a problem details document`() {
        testApplication {
            // Given
            application { configure(dependenciesReporting(HealthStatus.UP)) }

            // When
            val response = client.get("/unknown")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
            assertThat(response.headers["Content-Type"]).startsWith("application/problem+json")
        }
    }

    private fun dependenciesReporting(status: HealthStatus): Dependencies {
        return Dependencies(CheckHealth(HealthProbe { status }), CreateTask(InMemoryTaskRepository()))
    }
}
