package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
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
import java.util.UUID

class UpdateTaskRouteTest {
    @Test
    fun `given a task when updating title and description then it answers ok with the updated task`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")

            // When
            val response = client.updateTask(id, """{"title":"Buy oat milk","description":"Two liters"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            val body = bodyOf(response)
            assertThat(body.getValue("id").jsonPrimitive.content).isEqualTo(id)
            assertThat(body.getValue("title").jsonPrimitive.content).isEqualTo("Buy oat milk")
            assertThat(body.getValue("description").jsonPrimitive.content).isEqualTo("Two liters")
        }
    }

    @Test
    fun `given a task with a description when updating with a null description then the description is removed`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk","description":"Two liters"}""")

            // When
            val response = client.updateTask(id, """{"title":"Buy milk","description":null}""")

            // Then
            assertThat(bodyOf(response)["description"] ?: JsonNull).isEqualTo(JsonNull)
        }
    }

    @Test
    fun `given a task with a description when updating without description then the description is removed`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk","description":"Two liters"}""")

            // When
            val response = client.updateTask(id, """{"title":"Buy milk"}""")

            // Then
            assertThat(bodyOf(response)["description"] ?: JsonNull).isEqualTo(JsonNull)
        }
    }

    @Test
    fun `given a completed task when updating it then the creation and completion dates are kept`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")
            val completed = bodyOf(client.put("/api/v1/tasks/$id/completion"))

            // When
            val response = client.updateTask(id, """{"title":"Buy oat milk"}""")

            // Then
            val body = bodyOf(response)
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(body.getValue("createdAt")).isEqualTo(completed.getValue("createdAt"))
            assertThat(body.getValue("completedAt")).isEqualTo(completed.getValue("completedAt"))
        }
    }

    @Test
    fun `given a task when sending the same update twice then both answers are identical`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")
            val request = """{"title":"Buy oat milk","description":"Two liters"}"""
            val first = client.updateTask(id, request).bodyAsText()

            // When
            val second = client.updateTask(id, request).bodyAsText()

            // Then
            assertThat(second).isEqualTo(first)
        }
    }

    @Test
    fun `given an updated task when listing tasks then the list shows the new values`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")
            client.updateTask(id, """{"title":"Buy oat milk","description":"Two liters"}""")

            // When
            val response = client.get("/api/v1/tasks")

            // Then
            val task = Json.parseToJsonElement(response.bodyAsText()).jsonArray.single().jsonObject
            assertThat(task.getValue("title").jsonPrimitive.content).isEqualTo("Buy oat milk")
            assertThat(task.getValue("description").jsonPrimitive.content).isEqualTo("Two liters")
        }
    }

    @Test
    fun `given an invalid title or description when updating then it answers bad request and the task is unchanged`() {
        val invalidBodies =
            listOf(
                """{}""",
                """{"title":null}""",
                """{"title":""}""",
                """{"title":"   "}""",
                """{"title":"${"a".repeat(1000)}"}""",
                """{"title":"Buy oat milk","description":"  "}""",
                """{"title":"Buy oat milk","description":"${"a".repeat(1001)}"}""",
            )
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk","description":"Two liters"}""")

            invalidBodies.forEach { invalidBody ->
                // When
                val response = client.updateTask(id, invalidBody)

                // Then
                assertThat(response.status).describedAs(invalidBody).isEqualTo(HttpStatusCode.BadRequest)
                assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
            }
            val task = Json.parseToJsonElement(client.get("/api/v1/tasks").bodyAsText()).jsonArray.single().jsonObject
            assertThat(task.getValue("title").jsonPrimitive.content).isEqualTo("Buy milk")
            assertThat(task.getValue("description").jsonPrimitive.content).isEqualTo("Two liters")
        }
    }

    @Test
    fun `given an unknown or malformed id when updating then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()

            listOf(UUID.randomUUID().toString(), "not-a-uuid").forEach { id ->
                // When
                val response = client.updateTask(id, """{"title":"Buy milk"}""")

                // Then
                assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
                assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
            }
        }
    }

    private fun ApplicationTestBuilder.configureApplication() {
        application {
            configureApi(apiDependenciesReporting(HealthStatus.UP))
        }
    }

    private suspend fun ApplicationTestBuilder.postTask(body: String): String {
        val response =
            client.post("/api/v1/tasks") {
                contentType(ContentType.Application.Json)
                setBody(body)
            }
        return bodyOf(response).getValue("id").jsonPrimitive.content
    }

    private suspend fun bodyOf(response: HttpResponse): JsonObject {
        return Json.parseToJsonElement(response.bodyAsText()).jsonObject
    }

    private suspend fun HttpClient.updateTask(id: String, body: String): HttpResponse {
        return put("/api/v1/tasks/$id") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }
}
