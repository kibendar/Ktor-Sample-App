package com.example.com

import com.example.com.model.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        // GET all tasks
        get("/tasks") {
            call.respondText(
                contentType = ContentType.Text.Html,
                text = tasks.tasksAsTable()
            )
        }

        // GET tasks by priority
        get("/tasks/byPriority/{priority?}") {
            val priorityAsText = call.parameters["priority"]
            if (priorityAsText == null) {
                call.respond(HttpStatusCode.BadRequest)
                return@get
            }

            try {
                val priority = Priority.valueOf(priorityAsText)
                val tasksWithPriority = tasksByPriority(priority)

                if (tasksWithPriority.isEmpty()) {
                    call.respond(HttpStatusCode.NotFound)
                    return@get
                }

                call.respondText(
                    contentType = ContentType.Text.Html,
                    text = tasksWithPriority.tasksAsTable()
                )
            } catch (ex: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest)
            }
        }

        // GET task by name
        get("/tasks/byName/{taskName?}") {
            val name = call.parameters["taskName"]
            if (name == null) {
                call.respond(HttpStatusCode.BadRequest)
                return@get
            }

            val task = taskByName(name)
            if (task == null) {
                call.respond(HttpStatusCode.NotFound)
                return@get
            }

            call.respondText(
                contentType = ContentType.Text.Html,
                text = listOf(task).tasksAsTable()
            )
        }

        // POST new task
        post("/tasks") {
            val formContent = call.receiveParameters()

            val taskName = formContent["name"].toString()
            val taskDescription = formContent["description"].toString()
            val taskPriority = formContent["priority"].toString()

            if (taskName.isEmpty() || taskDescription.isEmpty() || taskPriority.isEmpty()) {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }

            try {
                val priority = Priority.valueOf(taskPriority)
                addTask(Task(taskName, taskDescription, priority))
                call.respond(HttpStatusCode.NoContent)
            } catch (ex: IllegalArgumentException) {
                call.respond(HttpStatusCode.BadRequest)
            } catch (ex: Exception) {
                call.respond(HttpStatusCode.BadRequest)
            }
        }
    }
}

