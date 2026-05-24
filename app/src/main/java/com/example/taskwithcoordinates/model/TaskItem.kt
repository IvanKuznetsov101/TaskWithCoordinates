package com.example.taskwithcoordinatesapp.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey val id: UUID,
    val title: String,
    val description: String,
    val datetime: String,
    val latitude: Double,
    val longitude: Double,
    val updatedAt: String?,
    val isCompleted: Boolean = false
)
