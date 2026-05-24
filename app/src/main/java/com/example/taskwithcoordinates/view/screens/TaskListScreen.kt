package com.example.taskwithcoordinatesapp.view.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskwithcoordinates.view.components.LocationTrackerWidget
import com.example.taskwithcoordinatesapp.view.components.TaskCard
import com.example.taskwithcoordinatesapp.viewmodel.FilterStatus
import com.example.taskwithcoordinatesapp.viewmodel.SortOrder

import com.example.taskwithcoordinatesapp.viewmodel.TaskViewModel

@Composable
fun TaskListScreen(
    viewModel: TaskViewModel,
    snackbarMessage: String?,
    onSnackbarShown: () -> Unit,
    onNavigateToDetail: (String?) -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val currentFilter by viewModel.filterStatus.collectAsState()
    val currentSort by viewModel.sortOrder.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        if (!snackbarMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onSnackbarShown()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.errorEvents.collect { errorMessage ->
            snackbarHostState.showSnackbar(errorMessage)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToDetail(null) }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Task list", fontSize = 28.sp)
                IconButton(onClick = { viewModel.refreshTasksManually() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                var expandedFilter by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { expandedFilter = true }) {
                        Text(currentFilter.name)
                    }
                    DropdownMenu(expanded = expandedFilter, onDismissRequest = { expandedFilter = false }) {
                        FilterStatus.entries.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.name) },
                                onClick = { viewModel.setFilter(status); expandedFilter = false }
                            )
                        }
                    }
                }

                var expandedSort by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { expandedSort = true }) {
                        Text(if (currentSort == SortOrder.DATE_DESC) "Newest" else "Oldest")
                    }
                    DropdownMenu(expanded = expandedSort, onDismissRequest = { expandedSort = false }) {
                        DropdownMenuItem(
                            text = { Text("Newest first") },
                            onClick = { viewModel.setSortOrder(SortOrder.DATE_DESC); expandedSort = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Oldest first") },
                            onClick = { viewModel.setSortOrder(SortOrder.DATE_ASC); expandedSort = false }
                        )
                    }
                }
                LocationTrackerWidget()
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (tasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tasks found")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(tasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onEdit = { onNavigateToDetail(task.id.toString()) },
                            onDelete = { viewModel.deleteTask(task) },
                            onToggleComplete = { viewModel.toggleTaskCompletion(task.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}