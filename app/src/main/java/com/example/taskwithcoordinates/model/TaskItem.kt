package com.example.taskwithcoordinatesapp.model

import java.util.UUID

data class TaskItem(
    val id: UUID,
    val title: String,
    val description: String,
    val datetime: String,
    val latitude: Double,
    val longitude: Double,
    val updatedAt: String?,
    val isCompleted: Boolean = false
)
