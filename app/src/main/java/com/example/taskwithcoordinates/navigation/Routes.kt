package com.example.taskwithcoordinates.navigation
import kotlinx.serialization.Serializable

@Serializable
object TaskListRoute

@Serializable
data class TaskDetailRoute(val taskId: String? = null)