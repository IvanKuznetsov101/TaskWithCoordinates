package com.example.taskwithcoordinatesapp.model

import java.util.UUID

data class TaskItem(
    val id: UUID,
    val title: String,
    val description: String,
    val dateTimeMillis: Long,
    val latitude: Double,
    val longitude: Double,
    val isCompleted: Boolean = false
)
