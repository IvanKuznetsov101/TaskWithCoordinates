package com.example.taskwithcoordinates

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.taskwithcoordinatesapp.view.screens.TaskScreen
import com.example.taskwithcoordinatesapp.viewmodel.TaskViewModel
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TaskScreen(viewModel = viewModel)
        }
    }
}