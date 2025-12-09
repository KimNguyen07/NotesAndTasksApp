package com.example.notesandtasksapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY id DESC")
    fun getTasksByUserId(userId: Int): Flow<List<TaskEntity>>
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTask(task: TaskEntity): Long
    
    @Delete
    suspend fun deleteTask(task: TaskEntity)
    
    @Query("DELETE FROM tasks WHERE id = :id AND userId = :userId")
    suspend fun deleteTaskById(id: Int, userId: Int)
    
    @Query("UPDATE tasks SET isDone = :isDone WHERE id = :id AND userId = :userId")
    suspend fun updateTaskStatus(id: Int, isDone: Boolean, userId: Int)
}

