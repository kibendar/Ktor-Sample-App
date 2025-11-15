package com.example.com

import com.example.com.model.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        route("/tasks") {
            // GET all tasks - returns JSON array
            get {
                call.respond(tasks)
            }

            // GET tasks by priority - returns JSON array
            get("/byPriority/{priority?}") {
                val priorityAsText = call.parameters["priority"]
                if (priorityAsText == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Priority parameter is required"))
                    return@get
                }

                try {
                    val priority = Priority.valueOf(priorityAsText)
                    val tasksWithPriority = tasksByPriority(priority)

                    if (tasksWithPriority.isEmpty()) {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "No tasks found with priority $priorityAsText"))
                        return@get
                    }

                    call.respond(tasksWithPriority)
                } catch (ex: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid priority. Valid values: Low, Medium, High, Vital"))
                }
            }

            // GET task by name - returns JSON object
            get("/byName/{taskName?}") {
                val name = call.parameters["taskName"]
                if (name == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Task name parameter is required"))
                    return@get
                }

                val task = taskByName(name)
                if (task == null) {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task '$name' not found"))
                    return@get
                }

                call.respond(task)
            }

            // POST new task - accepts and returns JSON
            post {
                try {
                    val task = call.receive<Task>()
                    addTask(task)
                    call.respond(HttpStatusCode.Created, task)
                } catch (ex: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid task data: ${ex.message}"))
                }
            }

            // PUT update task - accepts and returns JSON
            put("/{taskName?}") {
                val name = call.parameters["taskName"]
                if (name == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Task name parameter is required"))
                    return@put
                }

                try {
                    val updatedTask = call.receive<Task>()
                    val updated = updateTask(name, updatedTask)

                    if (updated) {
                        call.respond(HttpStatusCode.OK, updatedTask)
                    } else {
                        call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task '$name' not found"))
                    }
                } catch (ex: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid task data: ${ex.message}"))
                }
            }

            // DELETE task - returns JSON status
            delete("/{taskName?}") {
                val name = call.parameters["taskName"]
                if (name == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Task name parameter is required"))
                    return@delete
                }

                val deleted = deleteTask(name)
                if (deleted) {
                    call.respond(HttpStatusCode.OK, mapOf("message" to "Task '$name' deleted successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task '$name' not found"))
                }
            }
        }
    }
}

