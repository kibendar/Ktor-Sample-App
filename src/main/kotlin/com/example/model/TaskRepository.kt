package com.example.com.model

import com.example.com.Priority
import com.example.com.Task

val tasks = mutableListOf(
    Task("cleaning", "Clean the house", Priority.Low),
    Task("gardening", "Mow the lawn", Priority.Medium),
    Task("shopping", "Buy the groceries", Priority.High),
    Task("painting", "Paint the fence", Priority.Medium)
)

fun addTask(task: Task) {
    tasks.add(task)
}

fun tasksByPriority(priority: Priority) = tasks.filter {
    it.priority == priority
}

fun taskByName(name: String) = tasks.find {
    it.name.equals(name, ignoreCase = true)
}

fun updateTask(name: String, updatedTask: Task): Boolean {
    val index = tasks.indexOfFirst { it.name.equals(name, ignoreCase = true) }
    return if (index != -1) {
        tasks[index] = updatedTask
        true
    } else {
        false
    }
}

fun deleteTask(name: String): Boolean {
    return tasks.removeIf { it.name.equals(name, ignoreCase = true) }
}

