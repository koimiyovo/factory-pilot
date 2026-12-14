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
import java.time.Instant
import java.util.UUID

class UpdateTaskRouteTest {
    @Test
    fun `given a task when putting a new title and description then it answers ok and the list shows them`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")

            // When
            val response = client.updateTask(id, """{"title":"Buy bread","description":"Whole grain"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            val body = parse(response)
            assertThat(body.getValue("title").jsonPrimitive.content).isEqualTo("Buy bread")
            assertThat(body.getValue("description").jsonPrimitive.content).isEqualTo("Whole grain")
            val listed = Json.parseToJsonElement(client.get("/api/v1/tasks").bodyAsText()).jsonArray.single().jsonObject
            assertThat(listed.getValue("title").jsonPrimitive.content).isEqualTo("Buy bread")
            assertThat(listed.getValue("description").jsonPrimitive.content).isEqualTo("Whole grain")
        }
    }

    @Test
    fun `given a described task when putting a null description then the description is cleared`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk","description":"Semi-skimmed"}""")

            // When
            val response = client.updateTask(id, """{"title":"Buy milk","description":null}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(descriptionOf(response)).isNull()
        }
    }

    @Test
    fun `given a described task when putting without description then the description is cleared`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk","description":"Semi-skimmed"}""")

            // When
            val response = client.updateTask(id, """{"title":"Buy milk"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(descriptionOf(response)).isNull()
        }
    }

    @Test
    fun `given a task without description when putting a description then it is added`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")

            // When
            val response = client.updateTask(id, """{"title":"Buy milk","description":"Semi-skimmed"}""")

            // Then
            assertThat(descriptionOf(response)).isEqualTo("Semi-skimmed")
        }
    }

    @Test
    fun `given an invalid title when putting then it answers bad request and the task is unchanged`() {
        val invalidBodies =
            listOf(
                """{}""",
                """{"title":null}""",
                """{"title":""}""",
                """{"title":"   "}""",
                """{"title":"${"a".repeat(201)}"}""",
            )
        invalidBodies.forEach { body ->
            testApplication {
                // Given
                configureApplication()
                val id = postTask("""{"title":"Buy milk","description":"Semi-skimmed"}""")

                // When
                val response = client.updateTask(id, body)

                // Then
                assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
                assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
                assertUnchanged()
            }
        }
    }

    @Test
    fun `given an invalid description when putting then it answers bad request and the task is unchanged`() {
        val invalidDescriptions = listOf("   ", "a".repeat(1001))
        invalidDescriptions.forEach { description ->
            testApplication {
                // Given
                configureApplication()
                val id = postTask("""{"title":"Buy milk","description":"Semi-skimmed"}""")

                // When
                val response = client.updateTask(id, """{"title":"Buy bread","description":"$description"}""")

                // Then
                assertThat(response.status).isEqualTo(HttpStatusCode.BadRequest)
                assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
                assertUnchanged()
            }
        }
    }

    @Test
    fun `given an unknown id when putting then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = client.updateTask(UUID.randomUUID().toString(), """{"title":"Buy bread"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
            assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
        }
    }

    @Test
    fun `given an id that is not a uuid when putting then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = client.updateTask("not-a-uuid", """{"title":"Buy bread"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
            assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
        }
    }

    @Test
    fun `given a completed task when putting then the creation and completion dates are unchanged`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")
            val completed = parse(client.put("/api/v1/tasks/$id/completion"))

            // When
            val response = client.updateTask(id, """{"title":"Buy bread"}""")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            val body = parse(response)
            assertThat(body.getValue("createdAt")).isEqualTo(completed.getValue("createdAt"))
            assertThat(body.getValue("completedAt")).isEqualTo(completed.getValue("completedAt"))
        }
    }

    @Test
    fun `given the same put twice when sending the second then only the update time may differ`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")
            val first = client.updateTask(id, """{"title":"Buy bread","description":"Whole grain"}""").bodyAsText()

            // When
            val second = client.updateTask(id, """{"title":"Buy bread","description":"Whole grain"}""").bodyAsText()

            // Then
            assertThat(withoutUpdatedAt(second)).isEqualTo(withoutUpdatedAt(first))
        }
    }

    @Test
    fun `given a task when putting then updatedAt is refreshed in the response and in the list`() {
        testApplication {
            // Given
            val creationInstant = Instant.parse("2026-01-01T00:00:00Z")
            val updateInstant = Instant.parse("2026-01-02T00:00:00Z")
            val instants = ArrayDeque(listOf(creationInstant, updateInstant))
            configureApplicationAt { instants.removeFirst() }
            val id = postTask("""{"title":"Buy milk"}""")
            val created = Json.parseToJsonElement(client.get("/api/v1/tasks").bodyAsText()).jsonArray.single().jsonObject
            assertThat(created.getValue("updatedAt").jsonPrimitive.content).isEqualTo(creationInstant.toString())

            // When
            val body = parse(client.updateTask(id, """{"title":"Buy milk"}"""))

            // Then
            assertThat(body.getValue("updatedAt").jsonPrimitive.content).isEqualTo(updateInstant.toString())
            assertThat(body.getValue("createdAt").jsonPrimitive.content).isEqualTo(creationInstant.toString())
            val listed = Json.parseToJsonElement(client.get("/api/v1/tasks").bodyAsText()).jsonArray.single().jsonObject
            assertThat(listed.getValue("updatedAt")).isEqualTo(body.getValue("updatedAt"))
        }
    }

    @Test
    fun `given a task when completing it after a put then updatedAt is unchanged`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("""{"title":"Buy milk"}""")
            val updated = parse(client.updateTask(id, """{"title":"Buy bread"}"""))

            // When
            val completed = parse(client.put("/api/v1/tasks/$id/completion"))

            // Then
            assertThat(completed.getValue("updatedAt")).isEqualTo(updated.getValue("updatedAt"))
        }
    }

    private fun withoutUpdatedAt(json: String): JsonObject {
        return JsonObject(Json.parseToJsonElement(json).jsonObject - "updatedAt")
    }

    private suspend fun ApplicationTestBuilder.assertUnchanged() {
        val listed = Json.parseToJsonElement(client.get("/api/v1/tasks").bodyAsText()).jsonArray.single().jsonObject
        assertThat(listed.getValue("title").jsonPrimitive.content).isEqualTo("Buy milk")
        assertThat(listed.getValue("description").jsonPrimitive.content).isEqualTo("Semi-skimmed")
        assertThat(listed.getValue("updatedAt")).isEqualTo(listed.getValue("createdAt"))
    }

    private fun ApplicationTestBuilder.configureApplication() {
        configureApplicationAt { Instant.now() }
    }

    private fun ApplicationTestBuilder.configureApplicationAt(now: () -> Instant) {
        application {
            configureApi(apiDependenciesReportingAt(HealthStatus.UP, now))
        }
    }

    private suspend fun ApplicationTestBuilder.postTask(json: String): String {
        val response =
            client.post("/api/v1/tasks") {
                contentType(ContentType.Application.Json)
                setBody(json)
            }
        return parse(response).getValue("id").jsonPrimitive.content
    }

    private suspend fun parse(response: HttpResponse): JsonObject {
        return Json.parseToJsonElement(response.bodyAsText()).jsonObject
    }

    private suspend fun descriptionOf(response: HttpResponse): String? {
        val description = parse(response)["description"]
        if (description == null || description is JsonNull) {
            return null
        }
        return description.jsonPrimitive.content
    }

    private suspend fun HttpClient.updateTask(id: String, json: String): HttpResponse {
        return put("/api/v1/tasks/$id") {
            contentType(ContentType.Application.Json)
            setBody(json)
        }
    }
}
