package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import io.ktor.client.request.get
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
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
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
            assertThat(body.getValue("createdAt").jsonPrimitive.content).endsWith("Z")
            assertThat(body.getValue("updatedAt")).isEqualTo(body.getValue("createdAt"))
            assertThat(body.getValue("completedAt")).isEqualTo(JsonNull)
            assertThat(body).doesNotContainKey("completed")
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

    @Test
    fun `given no description when posting a task then the description is omitted`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = postTask("""{"title":"Buy milk"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.Created)
            assertThat(bodyOf(response)).doesNotContainKey("description")
        }
    }

    @Test
    fun `given a description when posting a task then the response and the list carry it`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = postTask("""{"title":"Buy milk","description":"Two litres"}""")
            val listed = Json.parseToJsonElement(client.get("/api/v1/tasks").bodyAsText()).jsonArray

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.Created)
            assertThat(bodyOf(response).getValue("description").jsonPrimitive.content).isEqualTo("Two litres")
            assertThat(listed.single().jsonObject.getValue("description").jsonPrimitive.content).isEqualTo("Two litres")
        }
    }

    @Test
    fun `given a description of 1000 characters when posting a task then it is created`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = postTask("""{"title":"Buy milk","description":"${"a".repeat(1000)}"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.Created)
        }
    }

    @Test
    fun `given an invalid description when posting a task then it answers a bad request problem and saves nothing`() {
        val invalidDescriptions = listOf("\"\"", "\"   \"", "\"${"a".repeat(1001)}\"")
        invalidDescriptions.forEach { invalidDescription ->
            testApplication {
                // Given
                configureApplication()

                // When
                val response = postTask("""{"title":"Buy milk","description":$invalidDescription}""")
                val listed = Json.parseToJsonElement(client.get("/api/v1/tasks").bodyAsText()).jsonArray

                // Then
                assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
                assertThat(response.headers[HttpHeaders.ContentType]).startsWith("application/problem+json")
                assertThat(listed).isEmpty()
            }
        }
    }

    private fun ApplicationTestBuilder.configureApplication() {
        application {
            configureApi(apiDependenciesReporting(HealthStatus.UP))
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
