package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import io.ktor.client.HttpClient
import io.ktor.client.request.patch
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
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.UUID

class CompleteTaskRouteTest {
    @Test
    fun `given an uncompleted task when completing it then it answers ok with the completed task`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")

            // When
            val response = client.completeTask(id)

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            val body = Json.parseToJsonElement(response.bodyAsText()).jsonObject
            assertThat(body.getValue("id").jsonPrimitive.content).isEqualTo(id)
            assertThat(body.getValue("title").jsonPrimitive.content).isEqualTo("Buy milk")
            assertThat(body.getValue("completedAt").jsonPrimitive.content).endsWith("Z")
            assertThat(body).doesNotContainKey("completed")
        }
    }

    @Test
    fun `given a completed task when completing it again then it answers ok with the completed task`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")
            client.completeTask(id)

            // When
            val response = client.completeTask(id)

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).contains(""""completedAt":"2""")
        }
    }

    @Test
    fun `given an unknown id when completing it then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = client.completeTask(UUID.randomUUID().toString())

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
            assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
        }
    }

    @Test
    fun `given an id that is not a uuid when completing it then it answers not found as problem json`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = client.completeTask("not-a-uuid")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.NotFound)
            assertThat(response.contentType()?.withoutParameters()).isEqualTo(problemJson)
        }
    }

    @Test
    fun `given a completed task when completing it again then the original completion time is kept`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")
            val first = completedAtOf(client.completeTask(id))

            // When
            val second = completedAtOf(client.completeTask(id))

            // Then
            assertThat(second).isEqualTo(first)
        }
    }

    @Test
    fun `given the api when patching a task then the route no longer exists`() {
        testApplication {
            // Given
            configureApplication()
            val id = postTask("Buy milk")

            // When
            val response =
                client.patch("/api/v1/tasks/$id") {
                    contentType(ContentType.Application.Json)
                    setBody("""{"completed":true}""")
                }

            // Then
            assertThat(response.status).isIn(HttpStatusCode.NotFound, HttpStatusCode.MethodNotAllowed)
        }
    }

    private fun ApplicationTestBuilder.configureApplication() {
        application {
            configureApi(apiDependenciesReporting(HealthStatus.UP))
        }
    }

    private suspend fun ApplicationTestBuilder.postTask(title: String): String {
        val response =
            client.post("/api/v1/tasks") {
                contentType(ContentType.Application.Json)
                setBody("""{"title":"$title"}""")
            }
        return Json.parseToJsonElement(response.bodyAsText()).jsonObject.getValue("id").jsonPrimitive.content
    }

    private suspend fun completedAtOf(response: HttpResponse): String {
        return Json.parseToJsonElement(response.bodyAsText()).jsonObject.getValue("completedAt").jsonPrimitive.content
    }

    private suspend fun HttpClient.completeTask(id: String): HttpResponse {
        return put("/api/v1/tasks/$id/completion")
    }
}
