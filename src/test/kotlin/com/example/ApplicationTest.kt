package com.example.com

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    @Test
    fun testGetAllTasks() = testApplication {
        application {
            module()
        }

        val response = client.get("/tasks")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("<table"))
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

        val response = client.post("/tasks") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded.toString())
            setBody(listOf("name" to "testing", "description" to "Test the app", "priority" to "High").formUrlEncode())
        }

        assertEquals(HttpStatusCode.NoContent, response.status)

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

        val response = client.post("/tasks") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded.toString())
            setBody(listOf("name" to "invalid", "description" to "Invalid priority", "priority" to "Invalid").formUrlEncode())
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun testPostNewTaskMissingFields() = testApplication {
        application {
            module()
        }

        val response = client.post("/tasks") {
            header(HttpHeaders.ContentType, ContentType.Application.FormUrlEncoded.toString())
            setBody(listOf("name" to "incomplete").formUrlEncode())
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }
}
