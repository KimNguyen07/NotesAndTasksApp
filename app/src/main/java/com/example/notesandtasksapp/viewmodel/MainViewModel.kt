package com.example.notesandtasksapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesandtasksapp.data.AppRepository
import com.example.notesandtasksapp.data.Note
import com.example.notesandtasksapp.data.Task
import com.example.notesandtasksapp.data.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AppRepository): ViewModel() {
    
    // ===== CURRENT USER STATE =====
    private val _currentUserId = MutableStateFlow<Int?>(null)
    val currentUserId = _currentUserId.asStateFlow()
    
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()
    
    // ===== NOTES STATE =====
    val notesState = _currentUserId.asStateFlow()
        .flatMapLatest { userId ->
            if (userId != null) {
                repository.getNotesByUserId(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    // ===== TASKS STATE =====
    val tasksState = _currentUserId.asStateFlow()
        .flatMapLatest { userId ->
            if (userId != null) {
                repository.getTasksByUserId(userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )
    
    // ===== AUTHENTICATION =====
    suspend fun login(email: String, password: String): Result<UserEntity> {
        return repository.login(email, password).also { result ->
            result.onSuccess { user ->
                _currentUserId.value = user.id
                _currentUser.value = user
            }
        }
    }
    
    suspend fun register(username: String, email: String, password: String): Result<UserEntity> {
        // Không tự động đăng nhập sau khi đăng ký
        // User phải đăng nhập thủ công sau đó
        return repository.register(username, email, password)
    }
    
    fun logout() {
        _currentUserId.value = null
        _currentUser.value = null
    }

    // ===== NOTES =====
    fun addNote(title: String, content: String) {
        val userId = _currentUserId.value
        if (userId != null && (title.isNotBlank() || content.isNotBlank())) {
            viewModelScope.launch {
                try {
                    val trimmedTitle = title.trim()
                    val trimmedContent = content.trim()
                    if (trimmedTitle.isNotBlank() || trimmedContent.isNotBlank()) {
                        repository.addNote(userId, trimmedTitle, trimmedContent)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun removeNote(id: Int) {
        val userId = _currentUserId.value
        if (userId != null) {
            viewModelScope.launch {
                repository.removeNote(userId, id)
            }
        }
    }

    // ===== TASKS =====
    fun addTask(title: String, content: String) {
        val userId = _currentUserId.value
        if (userId != null && (title.isNotBlank() || content.isNotBlank())) {
            viewModelScope.launch {
                try {
                    val trimmedTitle = title.trim()
                    val trimmedContent = content.trim()
                    if (trimmedTitle.isNotBlank() || trimmedContent.isNotBlank()) {
                        repository.addTask(userId, trimmedTitle, trimmedContent)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun removeTask(id: Int) {
        val userId = _currentUserId.value
        if (userId != null) {
            viewModelScope.launch {
                repository.removeTask(userId, id)
            }
        }
    }

    fun toggleTask(id: Int) {
        val userId = _currentUserId.value
        if (userId != null) {
            viewModelScope.launch {
                val task = tasksState.value.find { it.id == id }
                task?.let {
                    repository.toggleTask(userId, id, it.isDone)
                }
            }
        }
    }
}