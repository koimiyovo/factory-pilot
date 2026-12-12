package com.kyovo.factory.pilot.app

import com.kyovo.factory.pilot.application.CheckHealth
import com.kyovo.factory.pilot.application.CreateTask
import com.kyovo.factory.pilot.application.port.HealthProbe
import com.kyovo.factory.pilot.domain.HealthStatus
import com.kyovo.factory.pilot.infrastructure.task.InMemoryTaskRepository
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class CreateTaskRouteTest {
    @Test
    fun `given a valid title when posting a task then it answers created with location and body`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = postTask("""{"title":"Buy milk"}""")

            // Then
            val body = bodyOf(response)
            val id = body.getValue("id").jsonPrimitive.content
            assertThat(response.status).isEqualTo(HttpStatusCode.Created)
            assertThat(response.headers[HttpHeaders.Location]).isEqualTo("/api/v1/tasks/$id")
            assertThat(body.getValue("title").jsonPrimitive.content).isEqualTo("Buy milk")
            assertThat(body.getValue("completed").jsonPrimitive.boolean).isFalse()
        }
    }

    @Test
    fun `given a title surrounded by spaces when posting a task then the returned title is trimmed`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = postTask("""{"title":"  Buy milk  "}""")

            // Then
            assertThat(bodyOf(response).getValue("title").jsonPrimitive.content).isEqualTo("Buy milk")
        }
    }

    @Test
    fun `given a title of 200 characters when posting a task then it is created`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = postTask("""{"title":"${"a".repeat(200)}"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.Created)
        }
    }

    @Test
    fun `given an invalid title when posting a task then it answers a bad request problem`() {
        val invalidBodies =
            listOf(
                """{"title":""}""",
                """{"title":"   "}""",
                """{"title":"${"a".repeat(201)}"}""",
                """{}""",
                """{"title":null}""",
                """not json""",
            )
        invalidBodies.forEach { invalidBody ->
            testApplication {
                // Given
                configureApplication()

                // When
                val response = postTask(invalidBody)

                // Then
                assertThat(response.status).describedAs(invalidBody).isEqualTo(HttpStatusCode.BadRequest)
                assertThat(response.headers[HttpHeaders.ContentType]).startsWith("application/problem+json")
            }
        }
    }

    private fun ApplicationTestBuilder.configureApplication() {
        application {
            configure(Dependencies(CheckHealth(HealthProbe { HealthStatus.UP }), CreateTask(InMemoryTaskRepository())))
        }
    }

    private suspend fun ApplicationTestBuilder.postTask(body: String): HttpResponse {
        return client.post("/api/v1/tasks") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    private suspend fun bodyOf(response: HttpResponse): JsonObject {
        return Json.parseToJsonElement(response.bodyAsText()).jsonObject
    }
}
