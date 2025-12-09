package com.example.notesandtasksapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE userId = :userId ORDER BY id DESC")
    fun getNotesByUserId(userId: Int): Flow<List<NoteEntity>>
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNote(note: NoteEntity): Long
    
    @Delete
    suspend fun deleteNote(note: NoteEntity)
    
    @Query("DELETE FROM notes WHERE id = :id AND userId = :userId")
    suspend fun deleteNoteById(id: Int, userId: Int)
}

