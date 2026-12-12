package com.kyovo.factory.pilot.main

import com.kyovo.factory.pilot.infrastructure.api.configureApi
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class WiringTest {
    @Test
    fun `given the production wiring when calling health then the real adapters answer up`() {
        testApplication {
            // Given
            application { configureApi(wiredDependencies()) }

            // When
            val response = client.get("/health")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).isEqualTo("""{"status":"UP"}""")
        }
    }

    @Test
    fun `given the production wiring when posting a task then the real adapters answer created`() {
        testApplication {
            // Given
            application { configureApi(wiredDependencies()) }

            // When
            val response =
                client.post("/api/v1/tasks") {
                    contentType(ContentType.Application.Json)
                    setBody("""{"title":"Buy milk"}""")
                }

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.Created)
            assertThat(response.bodyAsText()).contains(""""title":"Buy milk"""")
        }
    }

    @Test
    fun `given the production wiring when listing tasks after creating one then the real adapters return it`() {
        testApplication {
            // Given
            application { configureApi(wiredDependencies()) }
            client.post("/api/v1/tasks") {
                contentType(ContentType.Application.Json)
                setBody("""{"title":"Buy milk"}""")
            }

            // When
            val response = client.get("/api/v1/tasks")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).contains(""""title":"Buy milk"""")
        }
    }
}
