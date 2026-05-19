package com.example.taskwithcoordinates

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.taskwithcoordinates.data.TaskRepository
import com.example.taskwithcoordinates.navigation.TaskDetailRoute
import com.example.taskwithcoordinates.navigation.TaskListRoute
import com.example.taskwithcoordinatesapp.view.screens.TaskDetailScreen
import com.example.taskwithcoordinatesapp.view.screens.TaskListScreen
import com.example.taskwithcoordinatesapp.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TaskViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = TaskRepository(applicationContext)
                return TaskViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = TaskListRoute) {
                    composable<TaskListRoute> { backStackEntry ->
                        val snackbarMessage = backStackEntry.savedStateHandle.get<String>("snackbar_msg")

                        TaskListScreen(
                            viewModel = viewModel,
                            snackbarMessage = snackbarMessage,
                            onSnackbarShown = {
                                backStackEntry.savedStateHandle.remove<String>("snackbar_msg")
                            },
                            onNavigateToDetail = { id -> navController.navigate(
                                TaskDetailRoute(
                                    taskId = id
                                )
                            ) }
                        )
                    }

                    composable<TaskDetailRoute> { backStackEntry ->
                        val args = backStackEntry.toRoute<TaskDetailRoute>()

                        TaskDetailScreen(
                            taskId = args.taskId,
                            viewModel = viewModel,
                            onBack = { message ->
                                if (message != null) {
                                    navController.previousBackStackEntry?.savedStateHandle?.set("snackbar_msg", message)
                                }
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}