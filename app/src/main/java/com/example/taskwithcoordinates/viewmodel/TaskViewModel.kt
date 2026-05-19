package com.example.taskwithcoordinatesapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.taskwithcoordinates.data.TaskRepository
import com.example.taskwithcoordinatesapp.model.TaskItem
import java.util.UUID

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {
    private val _tasks = mutableStateListOf<TaskItem>()
    val tasks: List<TaskItem> = _tasks

    init {
        loadTasks()
    }

    private fun loadTasks() {
        _tasks.clear()
        _tasks.addAll(repository.getTasks())
    }

    fun addTask(title: String, description: String, dateTimeMillis: Long, latitude: Double, longitude: Double) {
        val newTask = TaskItem(
            id = UUID.randomUUID(),
            title = title,
            description = description,
            dateTimeMillis = dateTimeMillis,
            latitude = latitude,
            longitude = longitude
        )
        repository.addTask(newTask)
        loadTasks()
    }

    fun updateTask(id: UUID, title: String, description: String, dateTimeMillis: Long, latitude: Double, longitude: Double) {
        val taskToUpdate = _tasks.find { it.id == id } ?: return
        val updatedTask = taskToUpdate.copy(
            title = title,
            description = description,
            dateTimeMillis = dateTimeMillis,
            latitude = latitude,
            longitude = longitude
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