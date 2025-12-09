package com.example.notesandtasksapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notesandtasksapp.ui.components.TaskItem
import com.example.notesandtasksapp.viewmodel.MainViewModel

@Composable
fun TasksScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    val tasks by viewModel.tasksState.collectAsState(initial = emptyList())
    val currentUserId by viewModel.currentUserId.collectAsState(initial = null)

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        // --- Back Button ---
        Button(onClick = onBack) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Input Task Title ---
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Task Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- Input Task Content ---
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Content") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // --- Add Task Button ---
        Button(
            onClick = {
                if (currentUserId == null) {
                    return@Button
                }
                if (title.isNotBlank() || content.isNotBlank()) {
                    viewModel.addTask(title.trim(), content.trim())  // gọi hàm thêm task trong ViewModel
                    title = ""    // reset title sau khi thêm
                    content = ""  // reset content sau khi thêm
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = currentUserId != null
        ) {
            Text("Add Task")
        }
        
        if (currentUserId == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Please login to add tasks",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- List Task ---
        if (tasks.isEmpty()) {
            Text("No tasks yet.", style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn {
                items(tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onToggle = { viewModel.toggleTask(task.id) },   // toggle trạng thái done
                        onDelete = { viewModel.removeTask(task.id) }    // xóa task
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}