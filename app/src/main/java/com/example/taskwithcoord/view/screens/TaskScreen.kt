package com.example.taskwithcoordinatesapp.view.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskwithcoordinatesapp.model.TaskItem
import com.example.taskwithcoordinatesapp.view.components.TaskCard
import com.example.taskwithcoordinatesapp.view.components.TaskDialog
import com.example.taskwithcoordinatesapp.viewmodel.TaskViewModel


@Composable
fun TaskScreen(viewModel: TaskViewModel) {
    val tasks = viewModel.tasks

    var showDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskItem?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                    contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Task list",
                    fontSize = 32.sp,
                )
            }

            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("It's still empty")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onEdit = {
                                taskToEdit = task
                                showDialog = true
                            },
                            onDelete = {
                                viewModel.deleteTask(task)
                            }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                taskToEdit = null
                showDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add task")
        }
    }

    if (showDialog) {
        TaskDialog(
            initialTask = taskToEdit,
            onDismiss = { showDialog = false },
            onConfirm = { title, description, dateTimeMillis, latitude, longitude ->
                val editingTask = taskToEdit
                if (editingTask == null) {
                    viewModel.addTask(
                        title, description, dateTimeMillis, latitude, longitude
                    )
                } else {
                    viewModel.updateTask(
                        editingTask.id,
                        title, description, dateTimeMillis, latitude, longitude
                    )
                }
                showDialog = false
            }
        )
    }
}