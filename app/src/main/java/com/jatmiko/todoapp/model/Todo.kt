package com.jatmiko.todoapp.model

data class Todo(
    val id: String = "",
    val title: String = "",
    val done: Boolean = false,
    val priority: String = "medium",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)