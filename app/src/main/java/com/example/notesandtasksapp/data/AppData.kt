package com.example.notesandtasksapp.data

object AppData {
    private var noteCounter = 0
    private var taskCounter = 0

    private val _notes = mutableListOf<Note>()
    val notes: List<Note> get() = _notes

    private val _tasks = mutableListOf<Task>()
    val tasks: List<Task> get() = _tasks

    fun addNote(title: String, content: String) {
        noteCounter += 1
        _notes.add(0, Note(id = noteCounter, title = title, content = content))
    }

    fun removeNote(id: Int) {
        _notes.removeAll { it.id == id }
    }

    fun addTask(title: String, content: String) {
        taskCounter += 1
        _tasks.add(
            0,
            Task(
                id = taskCounter,
                title = title,
                content = content
            )
        )
    }

    fun removeTask(id: Int) {
        _tasks.removeAll { it.id == id }
    }

    fun toggleTask(id: Int) {
        val idx = _tasks.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val t = _tasks[idx]
            _tasks[idx] = t.copy(isDone = !t.isDone)
        }
    }

    // optional: reset (useful for testing)
    fun clearAll() {
        _notes.clear(); _tasks.clear(); noteCounter = 0; taskCounter = 0
    }
}