package com.kyovo.factory.pilot.infrastructure.api

import com.kyovo.factory.pilot.domain.model.health.HealthStatus
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ListTasksRouteTest {
    @Test
    fun `given no task when getting the tasks then it answers ok with an empty array`() {
        testApplication {
            // Given
            configureApplication()

            // When
            val response = client.get("/api/v1/tasks")

            // Then
            assertThat(response.status).isEqualTo(HttpStatusCode.OK)
            assertThat(response.bodyAsText()).isEqualTo("[]")
        }
    }

    @Test
    fun `given three created tasks when getting the tasks then they come back in creation order with their fields`() {
        testApplication {
            // Given
            configureApplication()
            listOf("A", "B", "C").forEach { postTask(it) }

            // When
            val response = client.get("/api/v1/tasks")

            // Then
            val tasks = Json.parseToJsonElement(response.bodyAsText()).jsonArray.map { it.jsonObject }
            assertThat(tasks.map { it.getValue("title").jsonPrimitive.content }).containsExactly("A", "B", "C")
            assertThat(tasks.map { it.getValue("completedAt") }).containsOnly(JsonNull)
            assertThat(tasks.map { it.getValue("createdAt").jsonPrimitive.content }).hasSize(3).allSatisfy { assertThat(it).endsWith("Z") }
            assertThat(tasks).allSatisfy { assertThat(it).doesNotContainKey("completed") }
            assertThat(tasks.map { it.getValue("id").jsonPrimitive.content }).doesNotHaveDuplicates().hasSize(3)
        }
    }

    private fun ApplicationTestBuilder.configureApplication() {
        application {
            configureApi(apiDependenciesReporting(HealthStatus.UP))
        }
    }

    private suspend fun ApplicationTestBuilder.postTask(title: String) {
        client.post("/api/v1/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"$title"}""")
        }
    }
}
