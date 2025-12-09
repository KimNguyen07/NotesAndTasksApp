package com.example.notesandtasksapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.notesandtasksapp.LocalViewModelFactory
import com.example.notesandtasksapp.ui.screens.AddNoteScreen
import com.example.notesandtasksapp.ui.screens.AddTaskScreen
import com.example.notesandtasksapp.ui.screens.HomeScreen
import com.example.notesandtasksapp.ui.screens.LoginScreen
import com.example.notesandtasksapp.ui.screens.RegisterScreen
import com.example.notesandtasksapp.viewmodel.MainViewModel

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object AddNote : Screen("add_note")
    object AddTask : Screen("add_task")
}

@Composable
fun AppNavGraph() {
    val viewModelFactory = LocalViewModelFactory.current
    val vm: MainViewModel = viewModel(factory = viewModelFactory)
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Login.route) {

        // --- Login Screen ---
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = vm,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // --- Register Screen ---
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = vm,
                onRegisterSuccess = {
                    // Chuyển về màn hình đăng nhập sau khi đăng ký thành công
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // --- Home Screen ---
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = vm,
                onAddNote = { navController.navigate(Screen.AddNote.route) },
                onAddTask = { navController.navigate(Screen.AddTask.route) },
                onLogout = {
                    vm.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // --- Add Note Screen ---
        composable(Screen.AddNote.route) {
            AddNoteScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        // --- Add Task Screen ---
        composable(Screen.AddTask.route) {
            AddTaskScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
