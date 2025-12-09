package com.example.notesandtasksapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val title: String,
    val content: String
) {
    fun toNote() = Note(id, title, content)
    
    companion object {
        fun fromNote(note: Note, userId: Int) = NoteEntity(
            id = note.id,
            userId = userId,
            title = note.title,
            content = note.content
        )
    }
}

