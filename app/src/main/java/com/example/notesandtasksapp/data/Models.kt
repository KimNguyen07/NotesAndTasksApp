package com.example.notesandtasksapp.data

data class Note(
    val id: Int,
    val title: String,
    val content: String
)

data class Task(
    val id: Int,
    val title: String,
    val content: String,
    val isDone: Boolean = false
)