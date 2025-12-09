package com.example.notesandtasksapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.example.notesandtasksapp.data.AppDatabase
import com.example.notesandtasksapp.data.AppRepository
import com.example.notesandtasksapp.navigation.AppNavGraph
import com.example.notesandtasksapp.viewmodel.ViewModelFactory

val LocalRepository = compositionLocalOf<AppRepository> { 
    error("No AppRepository provided") 
}

val LocalViewModelFactory = compositionLocalOf<ViewModelFactory> { 
    error("No ViewModelFactory provided") 
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize database and repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AppRepository(
            database.userDao(),
            database.noteDao(), 
            database.taskDao()
        )
        val viewModelFactory = ViewModelFactory(repository)
        
        setContent {
            CompositionLocalProvider(
                LocalRepository provides repository,
                LocalViewModelFactory provides viewModelFactory
            ) {
                AppNavGraph()
            }
        }
    }
}