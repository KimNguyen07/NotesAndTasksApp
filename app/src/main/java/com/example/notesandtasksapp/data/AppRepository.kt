package com.example.notesandtasksapp.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppRepository(
    private val userDao: UserDao,
    private val noteDao: NoteDao, 
    private val taskDao: TaskDao
) {
    
    // ===== AUTHENTICATION =====
    suspend fun register(username: String, email: String, password: String): Result<UserEntity> {
        return try {
            // Check if email already exists
            val existingUser = userDao.getUserByEmail(email)
            if (existingUser != null) {
                return Result.failure(Exception("Email already registered"))
            }
            
            val user = UserEntity(
                username = username,
                email = email,
                password = password
            )
            val rowId = userDao.insertUser(user)
            // Query the user back to get the actual generated ID
            val insertedUser = userDao.getUserByEmail(email)
            if (insertedUser != null) {
                Result.success(insertedUser)
            } else {
                Result.failure(Exception("Failed to create user account"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun login(email: String, password: String): Result<UserEntity> {
        return try {
            val user = userDao.login(email, password)
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserById(userId: Int): UserEntity? {
        return userDao.getUserById(userId)
    }
    
    // ===== NOTES =====
    fun getNotesByUserId(userId: Int): Flow<List<Note>> {
        return noteDao.getNotesByUserId(userId).map { entities ->
            entities.map { it.toNote() }
        }
    }
    
    suspend fun addNote(userId: Int, title: String, content: String) {
        val note = NoteEntity(userId = userId, title = title, content = content)
        noteDao.insertNote(note)
    }
    
    suspend fun removeNote(userId: Int, id: Int) {
        noteDao.deleteNoteById(id, userId)
    }
    
    // ===== TASKS =====
    fun getTasksByUserId(userId: Int): Flow<List<Task>> {
        return taskDao.getTasksByUserId(userId).map { entities ->
            entities.map { it.toTask() }
        }
    }
    
    suspend fun addTask(userId: Int, title: String, content: String) {
        val task = TaskEntity(userId = userId, title = title, content = content, isDone = false)
        taskDao.insertTask(task)
    }
    
    suspend fun removeTask(userId: Int, id: Int) {
        taskDao.deleteTaskById(id, userId)
    }
    
    suspend fun toggleTask(userId: Int, id: Int, currentStatus: Boolean) {
        taskDao.updateTaskStatus(id, !currentStatus, userId)
    }
}

