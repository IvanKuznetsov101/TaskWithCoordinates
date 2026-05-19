package com.example.taskwithcoordinatesapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskwithcoordinates.data.TaskRepository
import com.example.taskwithcoordinatesapp.model.TaskItem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    private val _tasks = mutableStateListOf<TaskItem>()
    val tasks: List<TaskItem> = _tasks
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents

    init {
        loadTasks()
        refreshTasksManually()
    }
    private fun loadTasks() {
        _tasks.clear()
        _tasks.addAll(repository.getTasks())
    }

    fun addTask(title: String, description: String, datetime: String, latitude: Double, longitude: Double) {
        val currentFormattedTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

        val newTask = TaskItem(
            id = UUID.randomUUID(),
            title = title,
            description = description,
            datetime = datetime,
            latitude = latitude,
            longitude = longitude,
            updatedAt = currentFormattedTime,
            isCompleted = false
        )
        repository.addTask(newTask)
        loadTasks()
    }
    fun refreshTasksManually() {
        viewModelScope.launch {
            try {
                repository.fetchAndMergeRemoteTasks()
                loadTasks()
            } catch (e: Exception) {
                _errorEvents.emit("Failed to refresh: " + e.message)
            }
        }
    }
    fun updateTask(id: UUID, title: String, description: String, datetime: String, latitude: Double, longitude: Double) {
        val taskToUpdate = _tasks.find { it.id == id } ?: return
        val currentFormattedTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val updatedTask = taskToUpdate.copy(
            title = title,
            description = description,
            datetime = datetime,
            latitude = latitude,
            longitude = longitude,
            updatedAt = currentFormattedTime
        )
        repository.updateTask(updatedTask)
        loadTasks()
    }

    fun toggleTaskCompletion(id: UUID) {
        val taskToToggle = _tasks.find { it.id == id } ?: return
        val updatedTask = taskToToggle.copy(isCompleted = !taskToToggle.isCompleted)
        repository.updateTask(updatedTask)
        loadTasks()
    }

    fun deleteTask(task: TaskItem) {
        repository.deleteTask(task)
        loadTasks()
    }
}