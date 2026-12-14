package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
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
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

class DeleteTaskRouteTest {
    @Test
    fun `given an existing task when deleting it then it answers no content without body`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")

            // When
            val response = client.delete(taskPath(id))

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NoContent)
            assertThat(response.bodyAsText()).isEmpty()
        }
    }

    @Test
    fun `given a deleted task when listing the tasks then it is no longer listed`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")
            client.delete(taskPath(id))

            // When
            val ids = listedIds()

            // Then
            assertThat(ids).isEmpty()
        }
    }

    @Test
    fun `given several tasks when deleting one then the others remain unchanged`() {
        testApplication {
            // Given
            configureApplication()
            val first = postTask("First")
            val second = postTask("Second")
            val third = postTask("Third")
            val before = client.get(TASKS_PATH).bodyAsText()
            val expected = Json.parseToJsonElement(before).jsonArray.filter { it.jsonObject.getValue("id").jsonPrimitive.content != second }

            // When
            client.delete(taskPath(second))

            // Then
            val after = Json.parseToJsonElement(client.get(TASKS_PATH).bodyAsText()).jsonArray
            assertThat(after).isEqualTo(expected)
            assertThat(listedIds()).containsExactly(first, third)
        }
    }

    @Test
    fun `given a completed task when deleting it then it answers no content`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")
            client.put(taskCompletionPath(id))

            // When
            val response = client.delete(taskPath(id))

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NoContent)
        }
    }

    @Test
    fun `given an unknown id when deleting it then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = client.delete(taskPath(UUID.randomUUID().toString()))

            // Then
            assertNotFoundProblem(response)
        }
    }

    @Test
    fun `given an id that is not a uuid when deleting it then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = client.delete(taskPath("not-a-uuid"))

            // Then
            assertNotFoundProblem(response)
        }
    }

    @Test
    fun `given an already deleted task when deleting it again then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")
            client.delete(taskPath(id))

            // When
            val response = client.delete(taskPath(id))

            // Then
            assertNotFoundProblem(response)
        }
    }

    @Test
    fun `given a deleted task when completing it then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")
            client.delete(taskPath(id))

            // When
            val response = client.put(taskCompletionPath(id))

            // Then
            assertNotFoundProblem(response)
        }
    }

    @Test
    fun `given a deleted task when creating a task with the same title then it is created`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")
            client.delete(taskPath(id))

            // When
            val response = createTask("Buy milk")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.Created)
        }
    }

    private fun assertNotFoundProblem(response: HttpResponse) {
        assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
        assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
    }

    private fun ApplicationTestBuilder.configureApplication() {
        application {
            configureApi(apiDependenciesReporting(HealthStatus.UP))
        }
    }

    private suspend fun ApplicationTestBuilder.postTask(title: String): String {
        val response = createTask(title)
        return Json.parseToJsonElement(response.bodyAsText()).jsonObject.getValue("id").jsonPrimitive.content
    }

    private suspend fun ApplicationTestBuilder.createTask(title: String): HttpResponse {
        return client.postJson(title)
    }

    private suspend fun HttpClient.postJson(title: String): HttpResponse {
        return post(TASKS_PATH) {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"$title"}""")
        }
    }

    private suspend fun ApplicationTestBuilder.listedIds(): List<String> {
        val body = Json.parseToJsonElement(client.get(TASKS_PATH).bodyAsText()).jsonArray
        return body.map { it.jsonObject.getValue("id").jsonPrimitive.content }
    }
}
