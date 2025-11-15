package com.example.com

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testGetAllTasks() = testApplication {
        application {
            module()
        }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.get("/tasks")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(ContentType.Application.Json, response.contentType()?.withoutParameters())
        assertTrue(response.bodyAsText().contains("cleaning"))
    }

    @Test
    fun testGetTasksByPriority() = testApplication {
        application {
            module()
        }

        val response = client.get("/tasks/byPriority/High")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("shopping"))
    }

    @Test
    fun testGetTasksByPriorityInvalid() = testApplication {
        application {
            module()
        }

        val response = client.get("/tasks/byPriority/InvalidPriority")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun testGetTasksByPriorityMissing() = testApplication {
        application {
            module()
        }

        val response = client.get("/tasks/byPriority/")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun testGetTaskByName() = testApplication {
        application {
            module()
        }

        val response = client.get("/tasks/byName/cleaning")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("Clean the house"))
    }

    @Test
    fun testGetTaskByNameNotFound() = testApplication {
        application {
            module()
        }

        val response = client.get("/tasks/byName/nonexistent")
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun testPostNewTask() = testApplication {
        application {
            module()
        }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.post("/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"name":"testing","description":"Test the app","priority":"High"}""")
        }

        assertEquals(HttpStatusCode.Created, response.status)

        // Verify task was added
        val getResponse = client.get("/tasks/byName/testing")
        assertEquals(HttpStatusCode.OK, getResponse.status)
        assertTrue(getResponse.bodyAsText().contains("Test the app"))
    }

    @Test
    fun testPostNewTaskInvalidPriority() = testApplication {
        application {
            module()
        }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.post("/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"name":"invalid","description":"Invalid priority","priority":"Invalid"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun testPostNewTaskMissingFields() = testApplication {
        application {
            module()
        }
        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val response = client.post("/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"name":"incomplete"}""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }
}
