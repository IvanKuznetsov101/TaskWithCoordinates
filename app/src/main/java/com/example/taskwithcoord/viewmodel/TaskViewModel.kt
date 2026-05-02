package com.example.taskwithcoordinatesapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.taskwithcoordinatesapp.model.TaskItem
import java.util.UUID

class TaskViewModel : ViewModel() {
    private val _tasks = mutableStateListOf<TaskItem>()
    val tasks: List<TaskItem> = _tasks

    fun addTask(
        title: String,
        description: String,
        dateTimeMillis: Long,
        latitude: Double,
        longitude: Double
    ) {
        val task = TaskItem(
            id = UUID.randomUUID(),
            title = title,
            description = description,
            dateTimeMillis = dateTimeMillis,
            latitude = latitude,
            longitude = longitude
        )
        _tasks.add(task)
    }

    fun updateTask(
        id: UUID,
        title: String,
        description: String,
        dateTimeMillis: Long,
        latitude: Double,
        longitude: Double
    ) {
        val index = _tasks.indexOfFirst { it.id == id }
        _tasks[index] = _tasks[index].copy(
            title = title,
            description = description,
            dateTimeMillis = dateTimeMillis,
            latitude = latitude,
            longitude = longitude
        )
    }

    fun deleteTask(task: TaskItem) {
        _tasks.remove(task)
    }
}