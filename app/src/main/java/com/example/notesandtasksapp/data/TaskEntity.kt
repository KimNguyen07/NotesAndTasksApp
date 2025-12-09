package com.example.notesandtasksapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val title: String,
    val content: String,
    val isDone: Boolean = false
) {
    fun toTask() = Task(id, title, content, isDone)
    
    companion object {
        fun fromTask(task: Task, userId: Int) = TaskEntity(
            id = task.id,
            userId = userId,
            title = task.title,
            content = task.content,
            isDone = task.isDone
        )
    }
}

